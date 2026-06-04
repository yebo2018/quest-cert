## ADDED Requirements

### Requirement: Vue 3 project initialization
The system SHALL provide a Vue 3 project using Vite as build tool, TypeScript for type safety, and standard project configuration files.

#### Scenario: Project builds successfully
- **WHEN** developer runs `npm run build` in the frontend directory
- **THEN** the project compiles without TypeScript errors and produces production output

#### Scenario: Development server starts
- **WHEN** developer runs `npm run dev` in the frontend directory
- **THEN** the Vite dev server starts on port 5173 with HMR enabled

### Requirement: Directory structure
The system SHALL organize frontend code with directories for api, assets, components, layouts, router, stores, utils, and views.

#### Scenario: Standard directories exist
- **WHEN** developer inspects the src directory
- **THEN** the following directories exist: `api/`, `assets/`, `components/`, `layouts/`, `router/`, `stores/`, `utils/`, `views/`

### Requirement: Element Plus UI framework integration
The system SHALL integrate Element Plus component library with auto-import configured via unplugin-vue-components.

#### Scenario: Element Plus components available
- **WHEN** a Vue component uses an Element Plus component (e.g., ElButton)
- **THEN** the component renders correctly without manual import statements

### Requirement: Axios request wrapper
The system SHALL provide a configured Axios instance with base URL, timeout, request interceptor (for adding auth token), and response interceptor (for unified error handling).

#### Scenario: Request base URL configuration
- **WHEN** an API request is made using the Axios instance
- **THEN** the request URL is prefixed with the configured base API URL (e.g., /api)

#### Scenario: Response error interception
- **WHEN** the backend returns a non-200 business code
- **THEN** the interceptor shows an error notification to the user and rejects the promise

#### Scenario: 401 unauthorized handling
- **WHEN** the backend returns HTTP 401
- **THEN** the interceptor clears local auth state and redirects to the login page

### Requirement: Vue Router configuration
The system SHALL configure Vue Router with history mode, including a basic route structure with login page and main layout placeholder.

#### Scenario: Basic routes defined
- **WHEN** the application loads
- **THEN** routes for `/login` and `/` (main layout) are registered

#### Scenario: Navigation guard placeholder
- **WHEN** a user navigates to a protected route
- **THEN** the router guard checks for authentication token (placeholder logic for now)

### Requirement: Pinia state management
The system SHALL configure Pinia as the state management solution with a base user store placeholder.

#### Scenario: Pinia installed and configured
- **WHEN** the application initializes
- **THEN** Pinia is registered as a Vue plugin and stores are functional

#### Scenario: User store placeholder
- **WHEN** a component accesses the user store
- **THEN** the store provides placeholder state for token, userInfo, and basic actions (setToken, clearAuth)

### Requirement: Vite proxy configuration
The system SHALL configure Vite dev server to proxy `/api` requests to the backend server at localhost:8080.

#### Scenario: API proxy in development
- **WHEN** the frontend makes a request to `/api/xxx` in development mode
- **THEN** the request is proxied to `http://localhost:8080/api/xxx`
