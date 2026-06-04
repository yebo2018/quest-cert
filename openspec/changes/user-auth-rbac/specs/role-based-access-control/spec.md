## ADDED Requirements

### Requirement: JWT authentication filter
The system SHALL intercept all requests (except public endpoints) and validate JWT token from Authorization header.

#### Scenario: Valid token
- **WHEN** request contains header "Authorization: Bearer <valid_token>"
- **THEN** the request proceeds with authenticated user context

#### Scenario: Missing token on protected endpoint
- **WHEN** request to a protected endpoint has no Authorization header
- **THEN** system returns HTTP 401 with message "未认证，请先登录"

#### Scenario: Expired token
- **WHEN** request contains an expired JWT token
- **THEN** system returns HTTP 401 with message "登录已过期，请重新登录"

#### Scenario: Invalid token
- **WHEN** request contains a malformed or tampered JWT token
- **THEN** system returns HTTP 401

### Requirement: Role-based endpoint access
The system SHALL enforce role-based access control using @RequireRole annotation on controller methods.

#### Scenario: Authorized access
- **WHEN** user with SUPER_ADMIN role accesses an endpoint annotated @RequireRole("SUPER_ADMIN")
- **THEN** the request is allowed to proceed

#### Scenario: Unauthorized access
- **WHEN** user with STUDENT role accesses an endpoint annotated @RequireRole("SUPER_ADMIN")
- **THEN** system returns HTTP 403 with message "无权限访问"

#### Scenario: Multiple roles allowed
- **WHEN** endpoint is annotated @RequireRole({"SUPER_ADMIN", "TEACHER"})
- **THEN** users with either SUPER_ADMIN or TEACHER role can access it

### Requirement: Public endpoints configuration
The system SHALL allow unauthenticated access to explicitly configured public endpoints.

#### Scenario: Login endpoint is public
- **WHEN** unauthenticated user accesses POST /api/auth/login
- **THEN** the request is processed without authentication check

#### Scenario: Health endpoint is public
- **WHEN** unauthenticated user accesses GET /api/health
- **THEN** the request is processed without authentication check

### Requirement: User status check on critical operations
The system SHALL verify user account is still active during token validation.

#### Scenario: Disabled user with valid token
- **WHEN** a user's account is disabled while they have a valid token, and they make a request
- **THEN** system returns HTTP 401 with message "账号已被禁用"
