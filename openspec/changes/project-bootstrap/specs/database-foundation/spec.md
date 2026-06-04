## ADDED Requirements

### Requirement: Database creation
The system SHALL use a MySQL 8.0 database named `quest_cert` with UTF-8mb4 character set.

#### Scenario: Database character set
- **WHEN** the database is created
- **THEN** the default character set is utf8mb4 and collation is utf8mb4_general_ci

### Requirement: User table (sys_user)
The system SHALL provide a user table with fields: id (BIGINT, auto-increment PK), username (VARCHAR 50, unique, not null), password (VARCHAR 255, not null), nickname (VARCHAR 100), email (VARCHAR 100), phone (VARCHAR 20), avatar (VARCHAR 500), status (TINYINT, default 1, 1=enabled 0=disabled), create_time (DATETIME), update_time (DATETIME), deleted (TINYINT, default 0, logical delete).

#### Scenario: User table structure
- **WHEN** the migration script executes
- **THEN** the sys_user table is created with all specified fields and constraints

#### Scenario: Username uniqueness
- **WHEN** an insert attempts to create a user with an existing username
- **THEN** the database rejects the insert with a unique constraint violation

### Requirement: Role table (sys_role)
The system SHALL provide a role table with fields: id (BIGINT, auto-increment PK), role_code (VARCHAR 50, unique, not null), role_name (VARCHAR 100, not null), description (VARCHAR 500), status (TINYINT, default 1), create_time (DATETIME), update_time (DATETIME), deleted (TINYINT, default 0).

#### Scenario: Role table with initial data
- **WHEN** the migration script executes
- **THEN** the sys_role table is created and seeded with four roles: SUPER_ADMIN (超级管理员), TEACHER (教师考官), FINANCE (财务管理员), STUDENT (学生考生)

### Requirement: User-role association table (sys_user_role)
The system SHALL provide a many-to-many association table linking users to roles with fields: id (BIGINT, auto-increment PK), user_id (BIGINT, not null), role_id (BIGINT, not null), create_time (DATETIME).

#### Scenario: User-role association
- **WHEN** a user is assigned a role
- **THEN** a record is inserted into sys_user_role with the user_id and role_id

#### Scenario: Unique user-role pair
- **WHEN** the same user-role combination is inserted twice
- **THEN** the database rejects the duplicate via unique index on (user_id, role_id)

### Requirement: Operation log table (sys_operation_log)
The system SHALL provide an operation log table with fields: id (BIGINT, auto-increment PK), user_id (BIGINT), username (VARCHAR 50), operation (VARCHAR 200), method (VARCHAR 200), params (TEXT), ip (VARCHAR 50), status (TINYINT, 1=success 0=fail), error_msg (TEXT), duration (BIGINT, milliseconds), create_time (DATETIME).

#### Scenario: Log table structure
- **WHEN** the migration script executes
- **THEN** the sys_operation_log table is created for recording user operations

### Requirement: System configuration table (sys_config)
The system SHALL provide a system configuration table with fields: id (BIGINT, auto-increment PK), config_key (VARCHAR 100, unique, not null), config_value (TEXT), description (VARCHAR 500), create_time (DATETIME), update_time (DATETIME).

#### Scenario: Config table with initial data
- **WHEN** the migration script executes
- **THEN** the sys_config table is created and seeded with default configurations: site_name=Quest-Cert, payment_enabled=false

### Requirement: Common table conventions
All tables SHALL follow common conventions: use BIGINT auto-increment primary key named `id`, include `create_time` and `update_time` DATETIME fields, use TINYINT `deleted` field (0=not deleted, 1=deleted) for logical delete, use InnoDB engine.

#### Scenario: Table engine
- **WHEN** any table is created
- **THEN** it uses the InnoDB storage engine

#### Scenario: Logical delete field
- **WHEN** any business table is created
- **THEN** it includes a `deleted` TINYINT field defaulting to 0
