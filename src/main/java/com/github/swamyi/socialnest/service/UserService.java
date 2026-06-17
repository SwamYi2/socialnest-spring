package com.github.swamyi.socialnest.service;

import com.github.swamyi.socialnest.dto.UserDTO;
import com.github.swamyi.socialnest.dto.UserRequest;
import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.exception.UnauthorizedAccessException;
import com.github.swamyi.socialnest.mapper.ModelMapper;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.UserRepository;
import com.github.swamyi.socialnest.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final UserContext userContext;

    @Transactional
    public UserDTO createUser(UserRequest request) {
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password()); // TODO: Password encoding
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        
        User savedUser = userRepository.save(user);
        return modelMapper.toUserDTO(savedUser);
    }

    public UserDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(modelMapper::toUserDTO)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(modelMapper::toUserDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        User currentUser = userContext.getCurrentUser();
        if (!user.getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to update this user");
        }
        
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        
        return modelMapper.toUserDTO(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        User currentUser = userContext.getCurrentUser();
        if (!user.getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("You do not have permission to delete this user");
        }
        
        userRepository.delete(user);
    }
}
