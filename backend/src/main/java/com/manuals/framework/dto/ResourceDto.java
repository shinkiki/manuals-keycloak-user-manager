package com.manuals.framework.dto;

import com.manuals.framework.entity.ResourceType;

import java.time.Instant;
import java.util.UUID;

public record ResourceDto(
        UUID id,
        String resourceKey,
        String name,
        ResourceType type,
        String description,
        String metadata,
        Instant createdAt,
        Instant updatedAt
) {
}
