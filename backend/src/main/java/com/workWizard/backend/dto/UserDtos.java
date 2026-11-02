package com.workWizard.backend.dto;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserDtos {
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record TokenResponse(String token) {}

    public record CreateUserRequest(
            @NotBlank String username,
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotNull Role role) {}

    public record UpdateUserRequest(Role role, Boolean active) {}

    public record UserResponse(Long id, String username, String email, Role role, boolean active) {
        public static UserResponse of(User u) {
            return new UserResponse(u.getId(), u.getUsername(), u.getEmail(), u.getRole(), u.isActive());
        }
    }
}
