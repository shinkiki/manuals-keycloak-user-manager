package com.manuals.framework.controller;

import com.manuals.framework.dto.RoleRequest;
import com.manuals.framework.dto.RoleSummaryDto;
import com.manuals.framework.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/realms/{realmName}/roles")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class RoleController {

    private final KeycloakAdminService keycloakAdminService;

    public RoleController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<RoleSummaryDto> findAll(@PathVariable String realmName) {
        return keycloakAdminService.findAllRoles(realmName);
    }

    @GetMapping("/{roleName}")
    public RoleSummaryDto findByName(@PathVariable String realmName, @PathVariable String roleName) {
        return keycloakAdminService.findRoleByName(realmName, roleName);
    }

    @PostMapping
    public RoleSummaryDto create(@PathVariable String realmName, @Valid @RequestBody RoleRequest request) {
        return keycloakAdminService.createRole(realmName, request);
    }

    @PutMapping("/{roleName}")
    public RoleSummaryDto update(@PathVariable String realmName, @PathVariable String roleName,
                                  @Valid @RequestBody RoleRequest request) {
        return keycloakAdminService.updateRole(realmName, roleName, request);
    }

    @DeleteMapping("/{roleName}")
    public void delete(@PathVariable String realmName, @PathVariable String roleName) {
        keycloakAdminService.deleteRole(realmName, roleName);
    }
}
