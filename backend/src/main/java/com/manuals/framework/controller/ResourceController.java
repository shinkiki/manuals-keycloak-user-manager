package com.manuals.framework.controller;

import com.manuals.framework.dto.ResourceDto;
import com.manuals.framework.dto.ResourceRequest;
import com.manuals.framework.service.ResourceDefinitionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth/resources")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class ResourceController {

    private final ResourceDefinitionService service;

    public ResourceController(ResourceDefinitionService service) {
        this.service = service;
    }

    @GetMapping
    public List<ResourceDto> list() {
        return service.findAll();
    }

    @PostMapping
    public ResourceDto create(@Valid @RequestBody ResourceRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ResourceDto update(@PathVariable UUID id, @Valid @RequestBody ResourceRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
