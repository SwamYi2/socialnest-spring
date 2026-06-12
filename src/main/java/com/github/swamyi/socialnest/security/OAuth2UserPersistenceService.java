package com.github.swamyi.socialnest.security;

import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OAuth2UserPersistenceService {

    private final UserRepository userRepository;

    @Transactional
    public OAuth2User processOAuth2User(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            updateExistingUser(user, oAuth2User);
        } else {
            user = registerNewUser(oAuth2User);
        }

        return oAuth2User;
    }

    private User registerNewUser(OAuth2User oAuth2User) {
        User user = new User();
        user.setEmail(oAuth2User.getAttribute("email"));
        user.setFirstName(oAuth2User.getAttribute("given_name"));
        user.setLastName(oAuth2User.getAttribute("family_name"));
        user.setUsername(user.getEmail());
        user.setImage_url(oAuth2User.getAttribute("picture"));
        return userRepository.save(user);
    }

    private void updateExistingUser(User existingUser, OAuth2User oAuth2User) {
        existingUser.setFirstName(oAuth2User.getAttribute("given_name"));
        existingUser.setLastName(oAuth2User.getAttribute("family_name"));
        existingUser.setImage_url(oAuth2User.getAttribute("picture"));
        userRepository.save(existingUser);
    }
}
