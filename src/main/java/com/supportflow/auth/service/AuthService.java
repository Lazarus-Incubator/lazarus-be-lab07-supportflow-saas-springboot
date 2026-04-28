package com.supportflow.auth.service;

import com.supportflow.auth.dto.AuthUserResponse;
import com.supportflow.auth.dto.LoginRequest;
import com.supportflow.auth.dto.LoginResponse;
import com.supportflow.common.exception.DomainException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.JwtService;
import com.supportflow.users.entity.User;
import com.supportflow.users.enums.UserStatus;
import com.supportflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new DomainException("AUTHENTICATION_FAILED", "Credenciales inválidas."));

        if (user.getStatus() != UserStatus.ACTIVE || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new DomainException("AUTHENTICATION_FAILED", "Credenciales inválidas.");
        }

        AuthenticatedUser principal = new AuthenticatedUser(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCustomer() != null ? user.getCustomer().getId() : null
        );

        return new LoginResponse(
                jwtService.generateToken(principal),
                new AuthUserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole())
        );
    }
}
