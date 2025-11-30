package com.manuals.framework.repository;

import com.manuals.framework.entity.ResourceDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResourceDefinitionRepository extends JpaRepository<ResourceDefinition, UUID> {
    Optional<ResourceDefinition> findByResourceKey(String resourceKey);

    List<ResourceDefinition> findByResourceKeyIn(Collection<String> resourceKeys);
}
