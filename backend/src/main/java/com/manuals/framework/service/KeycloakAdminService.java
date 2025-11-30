package com.manuals.framework.service;

import com.manuals.framework.config.KeycloakAdminProperties;
import com.manuals.framework.dto.RealmSummaryDto;
import com.manuals.framework.dto.RoleSummaryDto;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeycloakAdminService {

    private final Keycloak keycloak;
    private final KeycloakAdminProperties properties;

    public KeycloakAdminService(Keycloak keycloak, KeycloakAdminProperties properties) {
        this.keycloak = keycloak;
        this.properties = properties;
    }

    public List<RealmSummaryDto> findAllRealms() {
        return keycloak.realms().findAll().stream()
                .map(realm -> new RealmSummaryDto(
                        realm.getRealm(),
                        realm.getDisplayName() != null ? realm.getDisplayName() : realm.getRealm(),
                        realm.isEnabled()
                ))
                .toList();
    }

    public List<RoleSummaryDto> findAllRoles() {
        RolesResource rolesResource = keycloak.realm(properties.realm()).roles();
        return rolesResource.list().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public RoleRepresentation createRole(RoleRepresentation representation) {
        keycloak.realm(properties.realm()).roles().create(representation);
        return keycloak.realm(properties.realm()).roles().get(representation.getName()).toRepresentation();
    }

    public void deleteRole(String roleName) {
        keycloak.realm(properties.realm()).roles().deleteRole(roleName);
    }
}
