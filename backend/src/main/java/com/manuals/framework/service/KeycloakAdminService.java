package com.manuals.framework.service;

import com.manuals.framework.config.KeycloakAdminProperties;
import com.manuals.framework.dto.*;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;

@Service
public class KeycloakAdminService {

    private final Keycloak keycloak;
    private final KeycloakAdminProperties properties;

    public KeycloakAdminService(Keycloak keycloak, KeycloakAdminProperties properties) {
        this.keycloak = keycloak;
        this.properties = properties;
    }

    private RealmResource getRealmResource(String realmName) {
        return keycloak.realm(realmName != null ? realmName : properties.realm());
    }

    // ==================== Realm ====================
    public List<RealmSummaryDto> findAllRealms() {
        return keycloak.realms().findAll().stream()
                .map(realm -> new RealmSummaryDto(
                        realm.getRealm(),
                        realm.getDisplayName() != null ? realm.getDisplayName() : realm.getRealm(),
                        realm.isEnabled()
                ))
                .toList();
    }

    // ==================== Users ====================
    public List<UserDto> findAllUsers(String realmName) {
        return getRealmResource(realmName).users().list().stream()
                .map(this::toUserDto)
                .toList();
    }

    public UserDto findUserById(String realmName, String userId) {
        UserRepresentation user = getRealmResource(realmName).users().get(userId).toRepresentation();
        return toUserDto(user);
    }

    public UserDto createUser(String realmName, UserRequest request) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(request.enabled());
        user.setEmailVerified(true);

        if (request.password() != null && !request.password().isBlank()) {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(request.password());
            credential.setTemporary(false);
            user.setCredentials(Collections.singletonList(credential));
        }

        Response response = getRealmResource(realmName).users().create(user);
        if (response.getStatus() == 201) {
            String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            return findUserById(realmName, userId);
        } else if (response.getStatus() == 409) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to create user");
        }
    }

    public UserDto updateUser(String realmName, String userId, UserRequest request) {
        UserResource userResource = getRealmResource(realmName).users().get(userId);
        UserRepresentation user = userResource.toRepresentation();
        
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(request.enabled());
        
        userResource.update(user);

        if (request.password() != null && !request.password().isBlank()) {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(request.password());
            credential.setTemporary(false);
            userResource.resetPassword(credential);
        }

        return findUserById(realmName, userId);
    }

    public void deleteUser(String realmName, String userId) {
        getRealmResource(realmName).users().get(userId).remove();
    }

    private UserDto toUserDto(UserRepresentation user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.isEnabled(),
                user.getCreatedTimestamp()
        );
    }

    // ==================== Roles ====================
    public List<RoleSummaryDto> findAllRoles(String realmName) {
        RolesResource rolesResource = getRealmResource(realmName).roles();
        return rolesResource.list().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public List<RoleSummaryDto> findAllRoles() {
        return findAllRoles(null);
    }

    public RoleSummaryDto findRoleByName(String realmName, String roleName) {
        RoleRepresentation role = getRealmResource(realmName).roles().get(roleName).toRepresentation();
        return new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L);
    }

    public RoleSummaryDto createRole(String realmName, RoleRequest request) {
        RoleRepresentation role = new RoleRepresentation();
        role.setName(request.name());
        role.setDescription(request.description());
        
        getRealmResource(realmName).roles().create(role);
        return findRoleByName(realmName, request.name());
    }

    public RoleRepresentation createRole(RoleRepresentation representation) {
        keycloak.realm(properties.realm()).roles().create(representation);
        return keycloak.realm(properties.realm()).roles().get(representation.getName()).toRepresentation();
    }

    public RoleSummaryDto updateRole(String realmName, String roleName, RoleRequest request) {
        RoleResource roleResource = getRealmResource(realmName).roles().get(roleName);
        RoleRepresentation role = roleResource.toRepresentation();
        
        role.setDescription(request.description());
        roleResource.update(role);
        
        return findRoleByName(realmName, roleName);
    }

    public void deleteRole(String realmName, String roleName) {
        getRealmResource(realmName).roles().deleteRole(roleName);
    }

    public void deleteRole(String roleName) {
        deleteRole(null, roleName);
    }

    // ==================== Groups ====================
    public List<GroupDto> findAllGroups(String realmName) {
        return getRealmResource(realmName).groups().groups().stream()
                .map(this::toGroupDto)
                .toList();
    }

    public GroupDto findGroupById(String realmName, String groupId) {
        GroupRepresentation group = getRealmResource(realmName).groups().group(groupId).toRepresentation();
        return toGroupDto(group);
    }

    public GroupDto createGroup(String realmName, GroupRequest request) {
        GroupRepresentation group = new GroupRepresentation();
        group.setName(request.name());
        
        Response response = getRealmResource(realmName).groups().add(group);
        if (response.getStatus() == 201) {
            String groupId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            return findGroupById(realmName, groupId);
        } else if (response.getStatus() == 409) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Group already exists");
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to create group");
        }
    }

    public GroupDto updateGroup(String realmName, String groupId, GroupRequest request) {
        GroupResource groupResource = getRealmResource(realmName).groups().group(groupId);
        GroupRepresentation group = groupResource.toRepresentation();
        
        group.setName(request.name());
        groupResource.update(group);
        
        return findGroupById(realmName, groupId);
    }

    public void deleteGroup(String realmName, String groupId) {
        getRealmResource(realmName).groups().group(groupId).remove();
    }

    public List<UserDto> getGroupMembers(String realmName, String groupId) {
        return getRealmResource(realmName).groups().group(groupId).members().stream()
                .map(this::toUserDto)
                .toList();
    }

    private GroupDto toGroupDto(GroupRepresentation group) {
        List<GroupDto> subGroups = group.getSubGroups() != null 
                ? group.getSubGroups().stream().map(this::toGroupDto).toList()
                : Collections.emptyList();
        return new GroupDto(
                group.getId(),
                group.getName(),
                group.getPath(),
                subGroups
        );
    }

    // ==================== Clients ====================
    public List<ClientDto> findAllClients(String realmName) {
        return getRealmResource(realmName).clients().findAll().stream()
                .filter(client -> !client.getClientId().startsWith("account") 
                        && !client.getClientId().equals("admin-cli")
                        && !client.getClientId().equals("broker")
                        && !client.getClientId().equals("realm-management")
                        && !client.getClientId().equals("security-admin-console"))
                .map(this::toClientDto)
                .toList();
    }

    public ClientDto findClientById(String realmName, String clientId) {
        ClientRepresentation client = getRealmResource(realmName).clients().get(clientId).toRepresentation();
        return toClientDto(client);
    }

    public ClientDto createClient(String realmName, ClientRequest request) {
        ClientRepresentation client = new ClientRepresentation();
        client.setClientId(request.clientId());
        client.setName(request.name());
        client.setDescription(request.description());
        client.setEnabled(request.enabled());
        client.setPublicClient(request.publicClient());
        client.setProtocol("openid-connect");
        client.setRedirectUris(request.redirectUris());
        client.setWebOrigins(request.webOrigins());
        
        Response response = getRealmResource(realmName).clients().create(client);
        if (response.getStatus() == 201) {
            String id = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            return findClientById(realmName, id);
        } else if (response.getStatus() == 409) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Client already exists");
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to create client");
        }
    }

    public ClientDto updateClient(String realmName, String id, ClientRequest request) {
        ClientResource clientResource = getRealmResource(realmName).clients().get(id);
        ClientRepresentation client = clientResource.toRepresentation();
        
        client.setName(request.name());
        client.setDescription(request.description());
        client.setEnabled(request.enabled());
        client.setPublicClient(request.publicClient());
        client.setRedirectUris(request.redirectUris());
        client.setWebOrigins(request.webOrigins());
        
        clientResource.update(client);
        return findClientById(realmName, id);
    }

    public void deleteClient(String realmName, String id) {
        getRealmResource(realmName).clients().get(id).remove();
    }

    private ClientDto toClientDto(ClientRepresentation client) {
        return new ClientDto(
                client.getId(),
                client.getClientId(),
                client.getName(),
                client.getDescription(),
                client.getProtocol(),
                client.isEnabled(),
                client.isPublicClient(),
                client.getRedirectUris(),
                client.getWebOrigins()
        );
    }

    // ==================== User Role Mappings ====================
    public List<RoleSummaryDto> getUserRealmRoles(String realmName, String userId) {
        return getRealmResource(realmName).users().get(userId).roles().realmLevel().listEffective().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public List<RoleSummaryDto> getAvailableRealmRolesForUser(String realmName, String userId) {
        return getRealmResource(realmName).users().get(userId).roles().realmLevel().listAvailable().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public void addRealmRolesToUser(String realmName, String userId, List<String> roleNames) {
        UserResource userResource = getRealmResource(realmName).users().get(userId);
        RolesResource rolesResource = getRealmResource(realmName).roles();
        
        List<RoleRepresentation> roles = roleNames.stream()
                .map(roleName -> rolesResource.get(roleName).toRepresentation())
                .toList();
        
        userResource.roles().realmLevel().add(roles);
    }

    public void removeRealmRolesFromUser(String realmName, String userId, List<String> roleNames) {
        UserResource userResource = getRealmResource(realmName).users().get(userId);
        RolesResource rolesResource = getRealmResource(realmName).roles();
        
        List<RoleRepresentation> roles = roleNames.stream()
                .map(roleName -> rolesResource.get(roleName).toRepresentation())
                .toList();
        
        userResource.roles().realmLevel().remove(roles);
    }

    // ==================== User Group Membership ====================
    public List<GroupDto> getUserGroups(String realmName, String userId) {
        return getRealmResource(realmName).users().get(userId).groups().stream()
                .map(this::toGroupDto)
                .toList();
    }

    public void addUserToGroup(String realmName, String userId, String groupId) {
        getRealmResource(realmName).users().get(userId).joinGroup(groupId);
    }

    public void removeUserFromGroup(String realmName, String userId, String groupId) {
        getRealmResource(realmName).users().get(userId).leaveGroup(groupId);
    }

    // ==================== Group Role Mappings ====================
    public List<RoleSummaryDto> getGroupRealmRoles(String realmName, String groupId) {
        return getRealmResource(realmName).groups().group(groupId).roles().realmLevel().listEffective().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public List<RoleSummaryDto> getAvailableRealmRolesForGroup(String realmName, String groupId) {
        return getRealmResource(realmName).groups().group(groupId).roles().realmLevel().listAvailable().stream()
                .map(role -> new RoleSummaryDto(role.getName(), role.getDescription(), role.isComposite() ? 1L : 0L))
                .toList();
    }

    public void addRealmRolesToGroup(String realmName, String groupId, List<String> roleNames) {
        GroupResource groupResource = getRealmResource(realmName).groups().group(groupId);
        RolesResource rolesResource = getRealmResource(realmName).roles();
        
        List<RoleRepresentation> roles = roleNames.stream()
                .map(roleName -> rolesResource.get(roleName).toRepresentation())
                .toList();
        
        groupResource.roles().realmLevel().add(roles);
    }

    public void removeRealmRolesFromGroup(String realmName, String groupId, List<String> roleNames) {
        GroupResource groupResource = getRealmResource(realmName).groups().group(groupId);
        RolesResource rolesResource = getRealmResource(realmName).roles();
        
        List<RoleRepresentation> roles = roleNames.stream()
                .map(roleName -> rolesResource.get(roleName).toRepresentation())
                .toList();
        
        groupResource.roles().realmLevel().remove(roles);
    }
}
