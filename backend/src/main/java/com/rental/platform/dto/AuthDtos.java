package com.rental.platform.dto;

import com.rental.platform.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;
import java.util.UUID;

public class AuthDtos {
    public record RegisterRequest(
        @NotBlank String fullName,
        @Email String email,
        @NotBlank String password,
        @NotEmpty Set<Role> roles
    ) {}

    public record LoginRequest(
        @Email String email,
        @NotBlank String password
    ) {}

    public record AuthResponse(
        String token,
        UUID userId,
        String email,
        String fullName,
        Set<Role> roles,
        Integer trustScore,
        String trustLevel
    ) {}
}
