package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.PostDTO;
import com.github.swamyi.socialnest.dto.PostRequest;
import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.mapper.ModelMapper;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.PostRepository;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public PostDTO createPost(PostRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        Post post = new Post();
        post.setContent(request.content());
        post.setUser(user);
        
        return modelMapper.toPostDTO(postRepository.save(post));
    }

    public PostDTO getPostById(Long id) {
        return postRepository.findById(id)
                .map(modelMapper::toPostDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
    }

    public List<PostDTO> getAllPosts() {
        return postRepository.findAll().stream()
                .map(modelMapper::toPostDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PostDTO updatePost(Long id, String content) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));
        
        post.setContent(content);
        return modelMapper.toPostDTO(postRepository.save(post));
    }

    @Transactional
    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResourceNotFoundException("Post not found with id: " + id);
        }
        postRepository.deleteById(id);
    }
}
