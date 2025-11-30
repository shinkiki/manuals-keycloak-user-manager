package com.manuals.framework.controller;

import com.manuals.framework.dto.RealmSummaryDto;
import com.manuals.framework.service.KeycloakAdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth/realms")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class RealmController {

    private final KeycloakAdminService keycloakAdminService;

    public RealmController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<RealmSummaryDto> findAll() {
        return keycloakAdminService.findAllRealms();
    }
}
