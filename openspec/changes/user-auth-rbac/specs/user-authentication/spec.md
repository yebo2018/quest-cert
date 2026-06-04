## ADDED Requirements

### Requirement: User login
The system SHALL authenticate users via username and password, returning a JWT token upon successful authentication.

#### Scenario: Successful login
- **WHEN** user sends POST /api/auth/login with valid username and password
- **THEN** system returns code 200 with JWT token, user info (id, username, nickname, roles), and token expiration time

#### Scenario: Wrong password
- **WHEN** user sends POST /api/auth/login with valid username but wrong password
- **THEN** system returns error code with message "用户名或密码错误"

#### Scenario: Account disabled
- **WHEN** user sends POST /api/auth/login with correct credentials but account status is disabled
- **THEN** system returns error code with message "账号已被禁用"

#### Scenario: User not found
- **WHEN** user sends POST /api/auth/login with non-existent username
- **THEN** system returns error code with message "用户名或密码错误"

### Requirement: Student self-registration
The system SHALL allow students to register with username, password, and optional nickname/email/phone.

#### Scenario: Successful registration
- **WHEN** a new user sends POST /api/auth/register with valid username and password
- **THEN** system creates user with STUDENT role, returns success

#### Scenario: Duplicate username
- **WHEN** registration request contains an existing username
- **THEN** system returns error with message "用户名已存在"

#### Scenario: Password validation
- **WHEN** registration password is less than 6 characters
- **THEN** system returns validation error

### Requirement: JWT token management
The system SHALL issue JWT tokens with 24-hour expiration containing user ID and roles.

#### Scenario: Token structure
- **WHEN** a token is issued
- **THEN** it contains claims: sub (user ID), username, roles, iat, exp (24h from iat)

#### Scenario: Token refresh
- **WHEN** authenticated user sends POST /api/auth/refresh with valid non-expired token
- **THEN** system returns a new token with refreshed expiration

### Requirement: Get current user info
The system SHALL return the authenticated user's profile information.

#### Scenario: Get user info
- **WHEN** authenticated user sends GET /api/auth/me with valid token
- **THEN** system returns user info: id, username, nickname, email, phone, avatar, roles

### Requirement: Change password
The system SHALL allow authenticated users to change their own password.

#### Scenario: Successful password change
- **WHEN** user sends PUT /api/auth/password with correct old password and valid new password
- **THEN** system updates password and returns success

#### Scenario: Wrong old password
- **WHEN** user sends PUT /api/auth/password with incorrect old password
- **THEN** system returns error with message "原密码错误"

### Requirement: Password encryption
The system SHALL store all passwords encrypted with BCrypt algorithm.

#### Scenario: Password stored encrypted
- **WHEN** a user is created or password is changed
- **THEN** the password stored in database is BCrypt hash, not plaintext

### Requirement: Default admin account
The system SHALL seed a default super admin account on first deployment.

#### Scenario: Admin account exists
- **WHEN** the system starts with fresh database migration
- **THEN** a user with username "admin", password "admin123456", and SUPER_ADMIN role exists
