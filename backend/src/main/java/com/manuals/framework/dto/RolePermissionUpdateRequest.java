package com.manuals.framework.dto;

import com.manuals.framework.entity.Action;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Set;

public record RolePermissionUpdateRequest(
        @NotBlank String roleName,
        List<@Valid ResourceActionAssignment> assignments
) {
    public record ResourceActionAssignment(
            @NotBlank String resourceKey,
            @NotEmpty Set<Action> actions
    ) {}
}
