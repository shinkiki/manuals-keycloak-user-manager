package com.manuals.framework.dto;

public record UserDto(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        Boolean enabled,
        Long createdTimestamp
) {
}
