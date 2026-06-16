package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.ReactionDTO;
import com.github.swamyi.socialnest.dto.ReactionRequest;
import com.github.swamyi.socialnest.dto.ReactionResponse;
import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.mapper.ModelMapper;
import com.github.swamyi.socialnest.model.*;
import com.github.swamyi.socialnest.repository.CommentRepository;
import com.github.swamyi.socialnest.repository.PostRepository;
import com.github.swamyi.socialnest.repository.ReactionRepository;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ModelMapper modelMapper;
    private final com.github.swamyi.socialnest.security.UserContext userContext;

    @Transactional
    public Object react(ReactionRequest request) {
        User user = userContext.getCurrentUser();

        if (request.postId() != null) {
            Post post = postRepository.findById(request.postId())
                    .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + request.postId()));
            return handlePostReaction(user, post, request.type());
        } else if (request.commentId() != null) {
            Comment comment = commentRepository.findById(request.commentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + request.commentId()));
            return handleCommentReaction(user, comment, request.type());
        } else {
            throw new IllegalArgumentException("Either postId or commentId must be provided");
        }
    }

    private ReactionResponse handlePostReaction(User user, Post post, Reaction.ReactionType type) {
        Optional<Reaction> existing = reactionRepository.findByUserAndPost(user, post);
        Reaction.ReactionType oldType = existing.map(Reaction::getType).orElse(null);

        if (type == Reaction.ReactionType.EMPTY || type == oldType) {
            if (existing.isPresent()) {
                reactionRepository.delete(existing.get());
                decrementPostCount(post.getId(), oldType);
            }
        } else {
            if (existing.isPresent()) {
                Reaction reaction = existing.get();
                reaction.setType(type);
                reactionRepository.save(reaction);
                decrementPostCount(post.getId(), oldType);
                incrementPostCount(post.getId(), type);
            } else {
                Reaction reaction = new Reaction();
                reaction.setUser(user);
                reaction.setPost(post);
                reaction.setType(type);
                reactionRepository.save(reaction);
                incrementPostCount(post.getId(), type);
            }
        }

        Post updatedPost = postRepository.findById(post.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found after update"));

        return new ReactionResponse(
                updatedPost.getLikeCount(),
                updatedPost.getDislikeCount(),
                type == Reaction.ReactionType.LIKE && type != oldType,
                type == Reaction.ReactionType.DISLIKE && type != oldType
        );
    }

    private void incrementPostCount(Long postId, Reaction.ReactionType type) {
        if (type == Reaction.ReactionType.LIKE) {
            postRepository.incrementLikeCount(postId);
        } else if (type == Reaction.ReactionType.DISLIKE) {
            postRepository.incrementDislikeCount(postId);
        }
    }

    private void decrementPostCount(Long postId, Reaction.ReactionType type) {
        if (type == Reaction.ReactionType.LIKE) {
            postRepository.decrementLikeCount(postId);
        } else if (type == Reaction.ReactionType.DISLIKE) {
            postRepository.decrementDislikeCount(postId);
        }
    }

    private ReactionDTO handleCommentReaction(User user, Comment comment, Reaction.ReactionType type) {
        Optional<Reaction> existing = reactionRepository.findByUserAndComment(user, comment);
        if (type == Reaction.ReactionType.EMPTY) {
            existing.ifPresent(reactionRepository::delete);
            return null;
        }
        if (existing.isPresent()) {
            Reaction reaction = existing.get();
            if (reaction.getType() == type) {
                reactionRepository.delete(reaction);
                return null; // Toggled off
            } else {
                reaction.setType(type);
                return modelMapper.toReactionDTO(reactionRepository.save(reaction));
            }
        } else {
            Reaction reaction = new Reaction();
            reaction.setUser(user);
            reaction.setComment(comment);
            reaction.setType(type);
            return modelMapper.toReactionDTO(reactionRepository.save(reaction));
        }
    }
}
