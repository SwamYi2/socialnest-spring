package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.PaginatedPostResponse;
import com.github.swamyi.socialnest.dto.PostDTO;
import com.github.swamyi.socialnest.dto.PostRequest;
import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.exception.UnauthorizedAccessException;
import com.github.swamyi.socialnest.mapper.ModelMapper;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final com.github.swamyi.socialnest.security.UserContext userContext;

    @Transactional
    public PostDTO createPost(PostRequest request) {
        User user = userContext.getCurrentUser();
        
        Post post = new Post();
        post.setContent(request.content());
        post.setUser(user);
        
        return modelMapper.toPostDTO(postRepository.save(post));
    }

    public PostDTO getPostById(Long id) {
        User currentUser = userContext.getUser();
        if (currentUser != null) {
            return postRepository.findPostWithReaction(currentUser.getId(), id)
                    .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        }
        return postRepository.findById(id)
                .map(modelMapper::toPostDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
    }

    public PaginatedPostResponse getPosts(Long cursor, int size) {
        Pageable pageable = PageRequest.of(0, size);
        User currentUser = userContext.getUser();
        List<PostDTO> postDTOs;

        if (currentUser != null) {
            // Personalized feed for authenticated users
            postDTOs = postRepository.findPostsWithReaction(currentUser.getId(), cursor, pageable);
        } else {
            // Public feed for unauthenticated users
            List<Post> posts;
            if (cursor == null) {
                posts = postRepository.findAllByOrderByIdDesc(pageable);
            } else {
                posts = postRepository.findByIdLessThanOrderByIdDesc(cursor, pageable);
            }
            postDTOs = posts.stream()
                    .map(modelMapper::toPostDTO)
                    .collect(Collectors.toList());
        }

        String nextCursor = null;
        if (!postDTOs.isEmpty() && postDTOs.size() == size) {
            nextCursor = postDTOs.get(postDTOs.size() - 1).id().toString();
        }

        return new PaginatedPostResponse(postDTOs, nextCursor);
    }

    @Transactional
    public PostDTO updatePost(Long id, String content) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        
        User currentUser = userContext.getCurrentUser();
        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to update this post");
        }
        
        post.setContent(content);
        return modelMapper.toPostDTO(postRepository.save(post));
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        
        User currentUser = userContext.getCurrentUser();
        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to delete this post");
        }
        
        postRepository.delete(post);
    }
}
