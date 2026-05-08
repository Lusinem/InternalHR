package com.example.hrm.dto;

import com.example.hrm.domain.Role;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record LoginRequest(
        @NotBlank(message = "Username is required") String username,
        @NotBlank(message = "Password is required") String password
    ) {
    }

    public record UserSummary(
        Long id,
        String username,
        String displayName,
        String email,
        Long employeeId,
        Set<Role> roles
    ) {
    }

    public record AuthResponse(
        String token,
        UserSummary user
    ) {
    }
}
