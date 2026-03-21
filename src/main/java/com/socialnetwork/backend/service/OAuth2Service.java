package com.socialnetwork.backend.service;

import com.socialnetwork.backend.entity.User;
import com.socialnetwork.backend.enums.Role;
import com.socialnetwork.backend.repository.UserRepository;
import com.socialnetwork.backend.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OAuth2Service {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public String processOAuth2User(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        String firstName = oAuth2User.getAttribute("given_name");
        String lastName = oAuth2User.getAttribute("family_name");
        String picture = oAuth2User.getAttribute("picture");

        // Vérifie si compte LOCAL existe — retourne null au lieu d'exception
        var existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent() && "LOCAL".equals(existingUser.get().getProvider())) {
            return null;
        }

        User user = existingUser.orElseGet(() -> {
            User newUser = User.builder()
                    .email(email)
                    .firstName(firstName)
                    .lastName(lastName)
                    .username(email.split("@")[0] + UUID.randomUUID().toString().substring(0, 5))
                    .password(UUID.randomUUID().toString())
                    .profilePicture(picture)
                    .provider("GOOGLE")
                    .role(Role.ROLE_USER)
                    .build();
            return userRepository.save(newUser);
        });

        return jwtService.generateToken(user);
    }
}