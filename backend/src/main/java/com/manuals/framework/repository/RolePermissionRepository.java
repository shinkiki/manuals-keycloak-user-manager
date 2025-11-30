package com.manuals.framework.repository;

import com.manuals.framework.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RolePermissionRepository extends JpaRepository<RolePermission, UUID> {
    List<RolePermission> findByRoleName(String roleName);

    List<RolePermission> findByRoleNameIn(Collection<String> roleNames);

    List<RolePermission> findByRoleNameInAndResourceResourceKey(Collection<String> roleNames, String resourceKey);

    Optional<RolePermission> findByRoleNameAndResourceResourceKey(String roleName, String resourceKey);

    void deleteByRoleName(String roleName);
}
