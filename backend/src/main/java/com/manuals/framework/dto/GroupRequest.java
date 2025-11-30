package com.manuals.framework.dto;

import jakarta.validation.constraints.NotBlank;

public record GroupRequest(
        @NotBlank(message = "Group name is required")
        String name
) {
}
