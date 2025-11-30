-- Seed canonical resource definitions
INSERT INTO resource_definition (id, resource_key, name, type, description, metadata, created_at, updated_at)
SELECT CAST('11111111-1111-1111-1111-111111111111' AS UUID), 'api:resources', 'Resource Definition API', 'API',
       'CRUD operations for RBAC resources', '{"category":"rbac"}', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM resource_definition WHERE resource_key = 'api:resources');

INSERT INTO resource_definition (id, resource_key, name, type, description, metadata, created_at, updated_at)
SELECT CAST('22222222-2222-2222-2222-222222222222' AS UUID), 'api:role-permissions', 'Role Permission API', 'API',
       'Assign resources to roles', '{"category":"rbac"}', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM resource_definition WHERE resource_key = 'api:role-permissions');

INSERT INTO resource_definition (id, resource_key, name, type, description, metadata, created_at, updated_at)
SELECT CAST('33333333-3333-3333-3333-333333333333' AS UUID), 'ui:permission-management', 'Permission Management UI', 'SCREEN',
       'Admin console view for RBAC', '{"category":"ui"}', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM resource_definition WHERE resource_key = 'ui:permission-management');

-- Helper to insert role-permission rows if missing
INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1' AS UUID), 'ROLE_SUPER_ADMIN', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'api:resources'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_SUPER_ADMIN' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2' AS UUID), 'ROLE_SUPER_ADMIN', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'api:role-permissions'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_SUPER_ADMIN' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3' AS UUID), 'ROLE_SUPER_ADMIN', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'ui:permission-management'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_SUPER_ADMIN' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1' AS UUID), 'ROLE_ADMIN', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'api:resources'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_ADMIN' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2' AS UUID), 'ROLE_ADMIN', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'api:role-permissions'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_ADMIN' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('ccccccc1-cccc-cccc-cccc-ccccccccccc1' AS UUID), 'ROLE_EDITOR', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'api:resources'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_EDITOR' AND rp.resource_id = rd.id
  );

INSERT INTO role_permission (id, role_name, resource_id, created_at, updated_at)
SELECT CAST('ccccccc2-cccc-cccc-cccc-ccccccccccc2' AS UUID), 'ROLE_EDITOR', rd.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM resource_definition rd
WHERE rd.resource_key = 'ui:permission-management'
  AND NOT EXISTS (
    SELECT 1 FROM role_permission rp WHERE rp.role_name = 'ROLE_EDITOR' AND rp.resource_id = rd.id
  );

-- Attach actions to the seeded relationships
INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1' AS UUID), 'MANAGE'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaa1' AS UUID) AND action = 'MANAGE'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2' AS UUID), 'MANAGE'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('aaaaaaa2-aaaa-aaaa-aaaa-aaaaaaaaaaa2' AS UUID) AND action = 'MANAGE'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3' AS UUID), 'MANAGE'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('aaaaaaa3-aaaa-aaaa-aaaa-aaaaaaaaaaa3' AS UUID) AND action = 'MANAGE'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1' AS UUID), 'MANAGE'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('bbbbbbb1-bbbb-bbbb-bbbb-bbbbbbbbbbb1' AS UUID) AND action = 'MANAGE'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2' AS UUID), 'WRITE'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbb2' AS UUID) AND action = 'WRITE'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('ccccccc1-cccc-cccc-cccc-ccccccccccc1' AS UUID), 'READ'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('ccccccc1-cccc-cccc-cccc-ccccccccccc1' AS UUID) AND action = 'READ'
);

INSERT INTO role_permission_actions (role_permission_id, action)
SELECT CAST('ccccccc2-cccc-cccc-cccc-ccccccccccc2' AS UUID), 'READ'
WHERE NOT EXISTS (
  SELECT 1 FROM role_permission_actions WHERE role_permission_id = CAST('ccccccc2-cccc-cccc-cccc-ccccccccccc2' AS UUID) AND action = 'READ'
);
