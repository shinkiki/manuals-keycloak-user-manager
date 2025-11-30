package com.manuals.framework.controller;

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
}
