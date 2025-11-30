package com.manuals.framework.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank(message = "Role name is required")
        String name,
        
        String description
) {
}
