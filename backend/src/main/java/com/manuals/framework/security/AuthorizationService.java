package com.manuals.framework.security;

import com.manuals.framework.entity.Action;
import com.manuals.framework.repository.RolePermissionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component("authz")
@Transactional(readOnly = true)
public class AuthorizationService {

    private final RolePermissionRepository rolePermissionRepository;
    private final String superRole;

    public AuthorizationService(RolePermissionRepository rolePermissionRepository,
                                @Value("${authz.super-role:ROLE_SUPER_ADMIN}") String superRole) {
        this.rolePermissionRepository = rolePermissionRepository;
        this.superRole = superRole;
    }

    public boolean hasPermission(Authentication authentication, String resourceKey, Action action) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Set<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        if (authorities.contains(superRole)) {
            return true;
        }

        List<String> roleAuthorities = authorities.stream()
                .filter(auth -> auth.startsWith("ROLE_"))
                .toList();

        if (roleAuthorities.isEmpty()) {
            return false;
        }

        return rolePermissionRepository.findByRoleNameInAndResourceResourceKey(roleAuthorities, resourceKey).stream()
                .anyMatch(permission -> permission.getActions().stream().anyMatch(stored -> stored.covers(action)));
    }
}
