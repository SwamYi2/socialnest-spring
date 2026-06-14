package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.ReactionDTO;
import com.github.swamyi.socialnest.dto.ReactionRequest;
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
    public ReactionDTO react(ReactionRequest request) {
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

    private ReactionDTO handlePostReaction(User user, Post post, Reaction.ReactionType type) {
        Optional<Reaction> existing = reactionRepository.findByUserAndPost(user, post);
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
            reaction.setPost(post);
            reaction.setType(type);
            return modelMapper.toReactionDTO(reactionRepository.save(reaction));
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
