package com.manuals.framework.controller;

import com.manuals.framework.dto.GroupDto;
import com.manuals.framework.dto.GroupRequest;
import com.manuals.framework.dto.RoleSummaryDto;
import com.manuals.framework.dto.UserDto;
import com.manuals.framework.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/realms/{realmName}/groups")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class GroupController {

    private final KeycloakAdminService keycloakAdminService;

    public GroupController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<GroupDto> findAll(@PathVariable String realmName) {
        return keycloakAdminService.findAllGroups(realmName);
    }

    @GetMapping("/{groupId}")
    public GroupDto findById(@PathVariable String realmName, @PathVariable String groupId) {
        return keycloakAdminService.findGroupById(realmName, groupId);
    }

    @PostMapping
    public GroupDto create(@PathVariable String realmName, @Valid @RequestBody GroupRequest request) {
        return keycloakAdminService.createGroup(realmName, request);
    }

    @PutMapping("/{groupId}")
    public GroupDto update(@PathVariable String realmName, @PathVariable String groupId, 
                           @Valid @RequestBody GroupRequest request) {
        return keycloakAdminService.updateGroup(realmName, groupId, request);
    }

    @DeleteMapping("/{groupId}")
    public void delete(@PathVariable String realmName, @PathVariable String groupId) {
        keycloakAdminService.deleteGroup(realmName, groupId);
    }

    @GetMapping("/{groupId}/members")
    public List<UserDto> getMembers(@PathVariable String realmName, @PathVariable String groupId) {
        return keycloakAdminService.getGroupMembers(realmName, groupId);
    }

    // ==================== Group Role Mappings ====================
    @GetMapping("/{groupId}/role-mappings/realm")
    public List<RoleSummaryDto> getGroupRealmRoles(@PathVariable String realmName, @PathVariable String groupId) {
        return keycloakAdminService.getGroupRealmRoles(realmName, groupId);
    }

    @GetMapping("/{groupId}/role-mappings/realm/available")
    public List<RoleSummaryDto> getAvailableRealmRoles(@PathVariable String realmName, @PathVariable String groupId) {
        return keycloakAdminService.getAvailableRealmRolesForGroup(realmName, groupId);
    }

    @PostMapping("/{groupId}/role-mappings/realm")
    public void addRealmRoles(@PathVariable String realmName, @PathVariable String groupId,
                              @RequestBody List<String> roleNames) {
        keycloakAdminService.addRealmRolesToGroup(realmName, groupId, roleNames);
    }

    @DeleteMapping("/{groupId}/role-mappings/realm")
    public void removeRealmRoles(@PathVariable String realmName, @PathVariable String groupId,
                                 @RequestBody List<String> roleNames) {
        keycloakAdminService.removeRealmRolesFromGroup(realmName, groupId, roleNames);
    }
}
