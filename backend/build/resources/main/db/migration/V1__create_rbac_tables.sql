CREATE TABLE IF NOT EXISTS resource_definition (
    id UUID PRIMARY KEY,
    resource_key VARCHAR(150) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(32) NOT NULL,
    description TEXT,
    metadata TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS role_permission (
    id UUID PRIMARY KEY,
    role_name VARCHAR(150) NOT NULL,
    resource_id UUID NOT NULL REFERENCES resource_definition(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_role_resource UNIQUE (role_name, resource_id)
);

CREATE TABLE IF NOT EXISTS role_permission_actions (
    role_permission_id UUID NOT NULL REFERENCES role_permission(id) ON DELETE CASCADE,
    action VARCHAR(32) NOT NULL,
    PRIMARY KEY (role_permission_id, action)
);
