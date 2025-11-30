package com.manuals.framework.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest(
        @NotBlank(message = "Username is required")
        String username,
        
        @Email(message = "Invalid email format")
        String email,
        
        String firstName,
        String lastName,
        String password,
        Boolean enabled
) {
}
