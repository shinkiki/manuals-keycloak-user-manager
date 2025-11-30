package com.manuals.framework.controller;

import com.manuals.framework.dto.ClientDto;
import com.manuals.framework.dto.ClientRequest;
import com.manuals.framework.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/realms/{realmName}/clients")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class ClientController {

    private final KeycloakAdminService keycloakAdminService;

    public ClientController(KeycloakAdminService keycloakAdminService) {
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping
    public List<ClientDto> findAll(@PathVariable String realmName) {
        return keycloakAdminService.findAllClients(realmName);
    }

    @GetMapping("/{id}")
    public ClientDto findById(@PathVariable String realmName, @PathVariable String id) {
        return keycloakAdminService.findClientById(realmName, id);
    }

    @PostMapping
    public ClientDto create(@PathVariable String realmName, @Valid @RequestBody ClientRequest request) {
        return keycloakAdminService.createClient(realmName, request);
    }

    @PutMapping("/{id}")
    public ClientDto update(@PathVariable String realmName, @PathVariable String id, 
                            @Valid @RequestBody ClientRequest request) {
        return keycloakAdminService.updateClient(realmName, id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String realmName, @PathVariable String id) {
        keycloakAdminService.deleteClient(realmName, id);
    }
}
