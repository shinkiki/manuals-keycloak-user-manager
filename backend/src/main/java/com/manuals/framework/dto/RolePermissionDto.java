package com.manuals.framework.dto;

import com.manuals.framework.entity.Action;

import java.util.Set;

public record RolePermissionDto(
        String roleName,
        ResourceDto resource,
        Set<Action> actions
) {
}
