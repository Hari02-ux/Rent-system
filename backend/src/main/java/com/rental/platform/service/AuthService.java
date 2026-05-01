package com.rental.platform.service;

import com.rental.platform.dto.AuthDtos;
import com.rental.platform.exception.ApiException;
import com.rental.platform.model.User;
import com.rental.platform.repository.UserRepository;
import com.rental.platform.security.AppUserDetails;
import com.rental.platform.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        userRepository.findByEmailIgnoreCase(request.email()).ifPresent(user -> {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        });

        User user = User.builder()
            .fullName(request.fullName())
            .email(request.email().toLowerCase())
            .passwordHash(passwordEncoder.encode(request.password()))
            .roles(request.roles())
            .trustScore(60)
            .trustLevel("MEDIUM")
            .build();

        User saved = userRepository.save(user);
        auditLogService.log("User", saved.getId().toString(), "REGISTERED", "New user account created");
        return toAuthResponse(saved);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return toAuthResponse(user);
    }

    private AuthDtos.AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(new AppUserDetails(user), Map.of("roles", user.getRoles()));
        return new AuthDtos.AuthResponse(
            token,
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getRoles(),
            user.getTrustScore(),
            user.getTrustLevel()
        );
    }
}
