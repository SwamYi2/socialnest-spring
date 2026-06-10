package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.CommentDTO;
import com.github.swamyi.socialnest.dto.CommentRequest;
import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.mapper.ModelMapper;
import com.github.swamyi.socialnest.model.Comment;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.CommentRepository;
import com.github.swamyi.socialnest.repository.PostRepository;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public CommentDTO createComment(CommentRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));
        Post post = postRepository.findById(request.postId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + request.postId()));
        
        Comment comment = new Comment();
        comment.setContent(request.content());
        comment.setUser(user);
        comment.setPost(post);
        
        return modelMapper.toCommentDTO(commentRepository.save(comment));
    }

    public List<CommentDTO> getCommentsByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(modelMapper::toCommentDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentDTO updateComment(Long id, String content) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
        
        comment.setContent(content);
        return modelMapper.toCommentDTO(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Comment not found with id: " + id);
        }
        commentRepository.deleteById(id);
    }
}
