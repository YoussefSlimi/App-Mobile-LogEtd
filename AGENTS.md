# LogEtdMobile — Project Context and Agent Instructions

## 1. Project Overview

LogEtdMobile is the Android mobile application for LogEtd, a student accommodation management project focused on student housing in Monastir, Tunisia.

The mobile application is being developed as part of a university Web-Mobile project. The web application and backend are developed separately by another team member.

The Android application must remain compatible with the existing backend and web application.

## 2. Technology Stack

- Android Studio
- Kotlin
- Jetpack Compose (UI)
- Spring Boot (existing backend)
- PostgreSQL (backend database)
- Room SQLite Database (client local persistence)
- DataStore Preferences (`SessionManager` for user session & token persistence)
- REST API
- Retrofit / OkHttp for API communication with JWT Auth Interceptor
- MVVM architecture
- Repository pattern

Do not introduce XML-based UI unless explicitly requested.

## 3. Shared Backend

The Android application must communicate with the existing Spring Boot backend.

The Android application must NOT:
- Connect directly to PostgreSQL.
- Create a separate backend.
- Duplicate business logic that belongs to the backend.
- Invent API endpoints, request DTOs or response DTOs.

The web application and Android application must use the same backend API.

API endpoint paths, request formats, response formats, authentication behavior and business rules must be verified using the project documentation, backend code or Postman collection before implementation.

## 4. Existing Backend Information

The documented API base URL in the Postman collection was:

http://localhost:8082

This port must be verified against the actual backend configuration.

For the Android Emulator, localhost on the development computer is generally accessed using:

http://10.0.2.2:8082

For a physical Android device, the computer's local network IP may be required.

Document any changes to the API base URL.

## 5. Authentication, Session & Roles

The documented roles include:

- TENANT
- OWNER
- ADMIN

User session persistence is managed via Jetpack Preferences DataStore (`SessionManager` singleton):
- Stores `userId`, `email`, `role`, `accessToken`, `refreshToken`, and `isLoggedIn`.
- Never stores passwords.
- `AuthInterceptor` automatically attaches `Authorization: Bearer <accessToken>` to OkHttp requests when available.
- Logout clears the local session without wiping local Room data and resets navigation to `NavRoutes.LOGIN`.

## 6. Main Functionalities

The backend documentation and Postman collection mention functionalities including:

- Authentication and registration
- Accommodation listings
- Listing details
- Bookings
- Visits
- Payments
- Messaging
- Reports
- Administration

The mobile implementation should be progressive.

Prioritize the TENANT experience first unless the project requirements indicate otherwise.

## 7. Architecture and Coding Guidelines

Use a clean and maintainable architecture.

Preferred architecture:

UI (Jetpack Compose)
    ↓
ViewModel / SessionManager
    ↓
Repository
    ↓
API Service (Retrofit) / Room Database (Local)
    ↓
Spring Boot Backend

Guidelines:

- UI logic should not directly perform HTTP requests.
- Use ViewModels to manage UI state.
- Use repositories to organize data access.
- Keep API services separate from UI.
- Use reusable Compose components where useful.
- Handle loading, success and error states.
- Avoid unnecessary complexity.
- Do not create excessive abstraction for simple functionality.
- Prefer readable code suitable for a university project.
- Explain briefly the purpose of important modifications.

## 8. Current Android Project

Project name: LogEtdMobile
Package name: `isimm.ing12.logetdmobile`
Language: Kotlin
UI: Jetpack Compose

## 9. Agent Working Rules

Before making changes:

1. Read this AGENTS.md file.
2. Read PROGRESS.md if it exists.
3. Inspect the existing files relevant to the task.
4. Avoid overwriting existing working code without inspecting it.
5. Verify backend API contracts before implementing API calls.

When working:

- Work progressively.
- Prioritize functional implementation over unnecessary theoretical explanations.
- Avoid implementing multiple unrelated features at once.
- Do not assume an endpoint exists.
- Do not silently change project architecture.
- Keep code compatible with the existing project.
- If a necessary backend detail is missing, identify it rather than inventing it.

After completing each task:

1. Update PROGRESS.md.
2. Record all files created, modified or deleted.
3. Describe what was implemented.
4. Describe dependencies added or changed.
5. Record build/test results.
6. Record errors or unresolved issues.
7. Identify the next recommended task.
8. Record relevant technical decisions.

The progress file must be sufficiently detailed for another AI agent to continue the project without relying on the previous conversation.

## 10. Git and Safety

Do not delete files or perform destructive modifications without authorization.
Do not commit, push or publish code unless explicitly requested.
Keep changes limited to the current task whenever possible.
