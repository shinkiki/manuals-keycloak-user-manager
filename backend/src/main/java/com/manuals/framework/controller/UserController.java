package com.manuals.framework.controller;

import com.manuals.framework.dto.GroupDto;
import com.manuals.framework.dto.RoleSummaryDto;
import com.manuals.framework.dto.UserDto;
import com.manuals.framework.dto.UserRequest;
import com.manuals.framework.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/realms/{realmName}/users")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class UserController {

    private final KeycloakAdminService keycloakAdminService;

    public UserController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<UserDto> findAll(@PathVariable String realmName) {
        return keycloakAdminService.findAllUsers(realmName);
    }

    @GetMapping("/{userId}")
    public UserDto findById(@PathVariable String realmName, @PathVariable String userId) {
        return keycloakAdminService.findUserById(realmName, userId);
    }

    @PostMapping
    public UserDto create(@PathVariable String realmName, @Valid @RequestBody UserRequest request) {
        return keycloakAdminService.createUser(realmName, request);
    }

    @PutMapping("/{userId}")
    public UserDto update(@PathVariable String realmName, @PathVariable String userId, 
                          @Valid @RequestBody UserRequest request) {
        return keycloakAdminService.updateUser(realmName, userId, request);
    }

    @DeleteMapping("/{userId}")
    public void delete(@PathVariable String realmName, @PathVariable String userId) {
        keycloakAdminService.deleteUser(realmName, userId);
    }

    // ==================== User Role Mappings ====================
    @GetMapping("/{userId}/role-mappings/realm")
    public List<RoleSummaryDto> getUserRealmRoles(@PathVariable String realmName, @PathVariable String userId) {
        return keycloakAdminService.getUserRealmRoles(realmName, userId);
    }

    @GetMapping("/{userId}/role-mappings/realm/available")
    public List<RoleSummaryDto> getAvailableRealmRoles(@PathVariable String realmName, @PathVariable String userId) {
        return keycloakAdminService.getAvailableRealmRolesForUser(realmName, userId);
    }

    @PostMapping("/{userId}/role-mappings/realm")
    public void addRealmRoles(@PathVariable String realmName, @PathVariable String userId,
                              @RequestBody List<String> roleNames) {
        keycloakAdminService.addRealmRolesToUser(realmName, userId, roleNames);
    }

    @DeleteMapping("/{userId}/role-mappings/realm")
    public void removeRealmRoles(@PathVariable String realmName, @PathVariable String userId,
                                 @RequestBody List<String> roleNames) {
        keycloakAdminService.removeRealmRolesFromUser(realmName, userId, roleNames);
    }

    // ==================== User Group Membership ====================
    @GetMapping("/{userId}/groups")
    public List<GroupDto> getUserGroups(@PathVariable String realmName, @PathVariable String userId) {
        return keycloakAdminService.getUserGroups(realmName, userId);
    }

    @PutMapping("/{userId}/groups/{groupId}")
    public void addUserToGroup(@PathVariable String realmName, @PathVariable String userId,
                               @PathVariable String groupId) {
        keycloakAdminService.addUserToGroup(realmName, userId, groupId);
    }

    @DeleteMapping("/{userId}/groups/{groupId}")
    public void removeUserFromGroup(@PathVariable String realmName, @PathVariable String userId,
                                    @PathVariable String groupId) {
        keycloakAdminService.removeUserFromGroup(realmName, userId, groupId);
    }
}
