package com.manuals.framework.controller;

import com.manuals.framework.dto.RolePermissionDto;
import com.manuals.framework.dto.RolePermissionUpdateRequest;
import com.manuals.framework.service.RolePermissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth/role-permissions")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class RolePermissionController {

    private final RolePermissionService service;

    public RolePermissionController(RolePermissionService service) {
        this.service = service;
    }

    @GetMapping
    public List<RolePermissionDto> getAll() {
        return service.findAll();
    }

    @GetMapping("/{roleName}")
    public List<RolePermissionDto> getPermissions(@PathVariable String roleName) {
        return service.findByRole(roleName);
    }

    @PutMapping("/{roleName}")
    public List<RolePermissionDto> upsert(@PathVariable String roleName,
                                          @Valid @RequestBody RolePermissionUpdateRequest request) {
        if (!roleName.equals(request.roleName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role name mismatch");
        }
        return service.updatePermissions(request);
    }

    @DeleteMapping("/{roleName}")
    public void deleteByRole(@PathVariable String roleName) {
        service.deleteByRole(roleName);
    }
}
