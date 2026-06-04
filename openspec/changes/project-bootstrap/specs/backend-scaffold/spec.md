## ADDED Requirements

### Requirement: Spring Boot project initialization
The system SHALL provide a Spring Boot 3.2.x project with Java 17, configured with Maven build tool and standard dependency management.

#### Scenario: Project compiles successfully
- **WHEN** developer runs `mvn clean compile` in the backend directory
- **THEN** the project compiles without errors

#### Scenario: Application starts successfully
- **WHEN** developer runs `mvn spring-boot:run` with valid database connection
- **THEN** the application starts on port 8080 and responds to health check

### Requirement: Layered architecture structure
The system SHALL organize code in a standard layered structure with config, common, and modules packages under `com.questcert`.

#### Scenario: Package structure exists
- **WHEN** developer inspects the source directory
- **THEN** the following packages exist: `config`, `common`, `common.result`, `common.exception`, `common.utils`, `modules`

### Requirement: Unified API response wrapper
The system SHALL wrap all API responses in a standard JSON format containing `code` (integer), `message` (string), and `data` (object/null) fields.

#### Scenario: Successful response format
- **WHEN** an API endpoint returns data successfully
- **THEN** the response body contains `{"code": 200, "message": "success", "data": <actual_data>}`

#### Scenario: Error response format
- **WHEN** an API endpoint encounters an error
- **THEN** the response body contains `{"code": <error_code>, "message": <error_message>, "data": null}`

### Requirement: Global exception handler
The system SHALL catch all unhandled exceptions and return them in the unified response format with appropriate HTTP status codes and business error codes.

#### Scenario: Parameter validation error
- **WHEN** a request fails parameter validation (e.g., @Valid annotation)
- **THEN** the system returns HTTP 400 with code 40001 and specific validation error message

#### Scenario: Uncaught runtime exception
- **WHEN** an unexpected RuntimeException occurs
- **THEN** the system returns HTTP 500 with code 50000 and generic error message, and logs the full stack trace

#### Scenario: Custom business exception
- **WHEN** business logic throws a custom BusinessException with code and message
- **THEN** the system returns the specified business error code and message

### Requirement: CORS configuration
The system SHALL allow cross-origin requests from the frontend development server (localhost:5173) in development profile.

#### Scenario: Frontend dev server CORS request
- **WHEN** the frontend at localhost:5173 sends a request to the backend at localhost:8080
- **THEN** the response includes appropriate CORS headers allowing the request

### Requirement: Logging configuration
The system SHALL configure Logback with console output for development and file output with daily rotation for production.

#### Scenario: Development logging
- **WHEN** the application runs with dev profile
- **THEN** logs are output to console with DEBUG level for `com.questcert` package

#### Scenario: Log format
- **WHEN** a log event occurs
- **THEN** the log entry includes timestamp, log level, thread name, logger name, and message

### Requirement: MyBatis-Plus integration
The system SHALL integrate MyBatis-Plus with auto-fill for create_time/update_time fields, logical delete support, and pagination plugin.

#### Scenario: Pagination plugin works
- **WHEN** a mapper method uses MyBatis-Plus Page object
- **THEN** the query is automatically paginated with total count

#### Scenario: Auto-fill timestamps
- **WHEN** an entity with create_time/update_time fields is inserted or updated
- **THEN** the timestamps are automatically filled without manual setting

### Requirement: Redis integration
The system SHALL configure Redis connection with Spring Data Redis and provide a RedisTemplate bean for caching operations.

#### Scenario: Redis connection
- **WHEN** the application starts with valid Redis configuration
- **THEN** the application connects to Redis successfully and RedisTemplate is available for injection

### Requirement: Flyway database migration
The system SHALL use Flyway for database schema management with migration scripts in `src/main/resources/db/migration/` directory.

#### Scenario: Auto migration on startup
- **WHEN** the application starts
- **THEN** Flyway automatically executes any pending migration scripts in version order

#### Scenario: Migration script naming
- **WHEN** a new migration script is added
- **THEN** it follows the naming convention `V{version}__{description}.sql`
