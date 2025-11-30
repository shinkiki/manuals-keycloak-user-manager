package com.manuals.framework.dto;

import com.manuals.framework.entity.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResourceRequest(
        @NotBlank String resourceKey,
        @NotBlank String name,
        @NotNull ResourceType type,
        String description,
        String metadata
) {
}
