package com.socialnetwork.backend.service.impl;

import com.socialnetwork.backend.dto.request.ForgotPasswordRequest;
import com.socialnetwork.backend.dto.request.ResetPasswordRequest;
import com.socialnetwork.backend.entity.PasswordResetToken;
import com.socialnetwork.backend.entity.User;
import com.socialnetwork.backend.repository.PasswordResetTokenRepository;
import com.socialnetwork.backend.repository.UserRepository;
import com.socialnetwork.backend.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Aucun compte trouvé avec cet email !"));

        tokenRepository.deleteByUser_Id(user.getId());

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .used(false)
                .build();

        tokenRepository.save(resetToken);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Réinitialisation de votre mot de passe");
        message.setText("Bonjour " + user.getFirstName() + ",\n\n"
                + "Vous avez demandé à réinitialiser votre mot de passe.\n\n"
                + "Cliquez sur ce lien pour réinitialiser votre mot de passe :\n"
                + "http://localhost:4200/auth/reset-password?token=" + token + "\n\n"
                + "Ce lien expire dans 15 minutes.\n\n"
                + "Si vous n'avez pas fait cette demande, ignorez cet email.");

        mailSender.send(message);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Token invalide !"));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Token expiré !");
        }

        if (resetToken.isUsed()) {
            throw new RuntimeException("Token déjà utilisé !");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }
}