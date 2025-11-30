package com.manuals.framework.service;

import com.manuals.framework.dto.ResourceDto;
import com.manuals.framework.dto.RolePermissionDto;
import com.manuals.framework.dto.RolePermissionUpdateRequest;
import com.manuals.framework.entity.RolePermission;
import com.manuals.framework.exception.ResourceNotFoundException;
import com.manuals.framework.repository.ResourceDefinitionRepository;
import com.manuals.framework.repository.RolePermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class RolePermissionService {

    private static final String RESOURCE_NOT_FOUND = "Resource not found: ";

    private final RolePermissionRepository rolePermissionRepository;
    private final ResourceDefinitionRepository resourceRepository;
    public RolePermissionService(RolePermissionRepository rolePermissionRepository,
                                 ResourceDefinitionRepository resourceRepository) {
        this.rolePermissionRepository = rolePermissionRepository;
        this.resourceRepository = resourceRepository;
    }

    @Transactional(readOnly = true)
    public List<RolePermissionDto> findByRole(String roleName) {
        return rolePermissionRepository.findByRoleName(roleName).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<RolePermissionDto> findAll() {
        return rolePermissionRepository.findAll().stream().map(this::toDto).toList();
    }

    public List<RolePermissionDto> updatePermissions(RolePermissionUpdateRequest request) {
        String roleName = request.roleName();
        List<RolePermissionUpdateRequest.ResourceActionAssignment> assignments = request.assignments() == null
                ? List.of()
                : request.assignments();

        List<String> resourceKeys = assignments.stream()
                .map(RolePermissionUpdateRequest.ResourceActionAssignment::resourceKey)
                .toList();

        Map<String, com.manuals.framework.entity.ResourceDefinition> resourceLookup = resourceKeys.isEmpty()
                ? Map.of()
                : resourceRepository.findByResourceKeyIn(resourceKeys)
                .stream()
                .collect(Collectors.toMap(com.manuals.framework.entity.ResourceDefinition::getResourceKey, Function.identity()));

        for (String resourceKey : resourceKeys) {
            if (!resourceLookup.containsKey(resourceKey)) {
                throw new ResourceNotFoundException(RESOURCE_NOT_FOUND + resourceKey);
            }
        }

        rolePermissionRepository.deleteByRoleName(roleName);

        List<RolePermission> entities = assignments.stream().map(assignment -> {
            RolePermission permission = new RolePermission();
            permission.setRoleName(roleName);
            permission.setResource(resourceLookup.get(assignment.resourceKey()));
            permission.setActions(new HashSet<>(assignment.actions()));
            return permission;
        }).toList();

        return rolePermissionRepository.saveAll(entities).stream().map(this::toDto).toList();
    }

    public void deleteByRole(String roleName) {
        rolePermissionRepository.deleteByRoleName(roleName);
    }

    private RolePermissionDto toDto(RolePermission entity) {
    var resource = entity.getResource();
    ResourceDto resourceDto = new ResourceDto(
        resource.getId(),
        resource.getResourceKey(),
        resource.getName(),
        resource.getType(),
        resource.getDescription(),
        resource.getMetadata(),
        resource.getCreatedAt(),
        resource.getUpdatedAt()
    );
    return new RolePermissionDto(entity.getRoleName(), resourceDto, entity.getActions());
    }
}
