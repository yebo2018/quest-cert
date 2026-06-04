## ADDED Requirements

### Requirement: List users with pagination
The system SHALL allow SUPER_ADMIN to query users with pagination, keyword search, and status filter.

#### Scenario: List all users
- **WHEN** admin sends GET /api/admin/users?page=1&size=10
- **THEN** system returns paginated user list with total count

#### Scenario: Search users
- **WHEN** admin sends GET /api/admin/users?keyword=zhang
- **THEN** system returns users whose username or nickname contains "zhang"

### Requirement: Create user
The system SHALL allow SUPER_ADMIN to create users with specified roles.

#### Scenario: Create teacher account
- **WHEN** admin sends POST /api/admin/users with username, password, and roleIds containing TEACHER role
- **THEN** system creates user with TEACHER role

#### Scenario: Create with duplicate username
- **WHEN** admin creates user with existing username
- **THEN** system returns error "用户名已存在"

### Requirement: Update user info
The system SHALL allow SUPER_ADMIN to update user profile information.

#### Scenario: Update nickname and email
- **WHEN** admin sends PUT /api/admin/users/{id} with new nickname and email
- **THEN** system updates the user's profile

### Requirement: Toggle user status
The system SHALL allow SUPER_ADMIN to enable or disable user accounts.

#### Scenario: Disable user
- **WHEN** admin sends PUT /api/admin/users/{id}/status with status=0
- **THEN** user account is disabled, user cannot login

#### Scenario: Enable user
- **WHEN** admin sends PUT /api/admin/users/{id}/status with status=1
- **THEN** user account is re-enabled

### Requirement: Reset user password
The system SHALL allow SUPER_ADMIN to reset any user's password.

#### Scenario: Reset password
- **WHEN** admin sends PUT /api/admin/users/{id}/password with new password
- **THEN** user's password is updated to the new BCrypt-encrypted password

### Requirement: Assign roles
The system SHALL allow SUPER_ADMIN to assign or change user roles.

#### Scenario: Assign multiple roles
- **WHEN** admin sends PUT /api/admin/users/{id}/roles with roleIds [1, 2]
- **THEN** user's roles are replaced with the specified roles

### Requirement: Delete user
The system SHALL allow SUPER_ADMIN to logically delete users.

#### Scenario: Delete user
- **WHEN** admin sends DELETE /api/admin/users/{id}
- **THEN** user is logically deleted (deleted=1), cannot login
