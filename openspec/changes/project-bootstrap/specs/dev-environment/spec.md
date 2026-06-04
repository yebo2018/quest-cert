## ADDED Requirements

### Requirement: Docker Compose development environment
The system SHALL provide a docker-compose.yml that orchestrates MySQL 8.0, Redis 7, backend, and frontend services for local development.

#### Scenario: One-command startup
- **WHEN** developer runs `docker-compose up` in the project root
- **THEN** all services start: MySQL on port 3306, Redis on port 6379, backend on port 8080, frontend on port 5173

#### Scenario: MySQL data persistence
- **WHEN** Docker Compose is stopped and restarted
- **THEN** MySQL data is preserved via a named volume

#### Scenario: Development without Docker
- **WHEN** developer prefers to run services individually
- **THEN** a separate `docker-compose.dev.yml` provides only infrastructure services (MySQL + Redis) without backend/frontend

### Requirement: Environment configuration management
The system SHALL separate configurations by environment (dev, prod) using Spring Boot profiles and .env files.

#### Scenario: Development profile
- **WHEN** the backend runs with `dev` profile
- **THEN** it connects to localhost MySQL/Redis with development credentials

#### Scenario: Environment variables in Docker
- **WHEN** services run in Docker Compose
- **THEN** database credentials and Redis host are injected via environment variables from .env file

#### Scenario: Env example file
- **WHEN** developer checks out the project
- **THEN** a `.env.example` file documents all required environment variables with placeholder values

### Requirement: Git ignore configuration
The system SHALL provide a comprehensive .gitignore that excludes build outputs, IDE files, environment files, and dependency directories.

#### Scenario: Ignored files
- **WHEN** developer runs `git status`
- **THEN** the following are ignored: `target/`, `node_modules/`, `.env`, `*.class`, `.idea/`, `.vscode/`, `dist/`, `*.log`

### Requirement: EditorConfig
The system SHALL provide an .editorconfig file enforcing consistent coding style across editors.

#### Scenario: Code style rules
- **WHEN** a developer opens files in any EditorConfig-compatible editor
- **THEN** the editor applies: UTF-8 encoding, LF line endings, 4-space indentation for Java, 2-space indentation for Vue/TS/JSON, trailing whitespace trimming

### Requirement: README documentation
The system SHALL provide a README.md with project overview, tech stack description, prerequisites, quick start guide, project structure, and development conventions.

#### Scenario: Quick start section
- **WHEN** a new developer reads the README
- **THEN** they can find step-by-step instructions to start the development environment within 5 minutes

### Requirement: Frontend code formatting
The system SHALL configure ESLint and Prettier for the frontend project with consistent rules.

#### Scenario: Lint check
- **WHEN** developer runs `npm run lint` in the frontend directory
- **THEN** ESLint checks all .vue, .ts, .tsx files for style violations

#### Scenario: Format check
- **WHEN** developer runs `npm run format` in the frontend directory
- **THEN** Prettier formats all source files according to project rules
