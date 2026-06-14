package com.github.swamyi.socialnest.security;

import com.github.swamyi.socialnest.exception.ResourceNotFoundException;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
@Getter
@Setter
public class UserContext {
    private String email;
    private User user;

    private final UserRepository userRepository;

    public UserContext(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUser() {
        if (user == null && email != null) {
            user = userRepository.findByEmail(email).orElse(null);
        }
        return user;
    }

    public User getCurrentUser() {
        User u = getUser();
        if (u == null) {
            throw new ResourceNotFoundException("Authenticated user not found");
        }
        return u;
    }
}
