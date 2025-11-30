package com.manuals.framework.service;

import com.manuals.framework.dto.ResourceDto;
import com.manuals.framework.dto.ResourceRequest;
import com.manuals.framework.entity.ResourceDefinition;
import com.manuals.framework.exception.DuplicateResourceException;
import com.manuals.framework.exception.ResourceNotFoundException;
import com.manuals.framework.repository.ResourceDefinitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ResourceDefinitionService {

    private static final String RESOURCE_NOT_FOUND = "Resource not found: ";

    private final ResourceDefinitionRepository repository;

    public ResourceDefinitionService(ResourceDefinitionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ResourceDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResourceDto findById(UUID id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NOT_FOUND + id)));
    }

    public ResourceDto create(ResourceRequest request) {
        repository.findByResourceKey(request.resourceKey())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Resource key already exists: " + existing.getResourceKey());
                });
        ResourceDefinition entity = new ResourceDefinition();
        apply(entity, request);
        return toDto(repository.save(entity));
    }

    public ResourceDto update(UUID id, ResourceRequest request) {
        ResourceDefinition entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NOT_FOUND + id));
        repository.findByResourceKey(request.resourceKey())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Resource key already exists: " + other.getResourceKey());
                });
        apply(entity, request);
        return toDto(entity);
    }

    public void delete(UUID id) {
        ResourceDefinition entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NOT_FOUND + id));
        repository.delete(entity);
    }

    private void apply(ResourceDefinition entity, ResourceRequest request) {
        entity.setResourceKey(request.resourceKey());
        entity.setName(request.name());
        entity.setType(request.type());
        entity.setDescription(request.description());
        entity.setMetadata(request.metadata());
    }

    private ResourceDto toDto(ResourceDefinition entity) {
        return new ResourceDto(
                entity.getId(),
                entity.getResourceKey(),
                entity.getName(),
                entity.getType(),
                entity.getDescription(),
                entity.getMetadata(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
