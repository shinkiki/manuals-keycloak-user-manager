package com.manuals.framework.controller;

import com.manuals.framework.dto.RoleSummaryDto;
import com.manuals.framework.service.KeycloakAdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth/roles")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class RoleController {

    private final KeycloakAdminService keycloakAdminService;

    public RoleController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<RoleSummaryDto> findAll() {
        return keycloakAdminService.findAllRoles();
    }
}
