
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
- REST API
- Retrofit / OkHttp for API communication (planned)
- MVVM architecture (planned)
- Repository pattern (planned)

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

## 5. Authentication and Roles

The documented roles include:

- TENANT
- OWNER
- ADMIN

The documented authentication endpoints include:

- POST /api/v1/auth/register
- POST /api/v1/auth/login

The documented login payload example:

{
"identifier": "user email",
"password": "password"
}

The login response is expected to contain authentication information including accessToken, refreshToken and user information, according to the Postman collection.

Verify the exact DTOs and behavior before implementation.

Authentication tokens must be handled securely. Do not expose passwords or tokens in logs, source code or documentation.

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

Suggested implementation order:

1. Project configuration and architecture
2. API connectivity
3. Authentication (login and registration)
4. Navigation and session management
5. Accommodation listing
6. Accommodation details
7. Booking
8. Visits
9. Payments
10. Messaging
11. Other functionalities according to requirements

## 7. Architecture and Coding Guidelines

Use a clean and maintainable architecture.

Preferred architecture:

UI (Jetpack Compose)
↓
ViewModel
↓
Repository
↓
API Service (Retrofit)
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

Package name:

isimm.ing12.logetdmobile

Language: Kotlin

UI: Jetpack Compose

The initial project was created using Android Studio's Empty Activity template.

MainActivity.kt currently contains the default Android Studio Compose Greeting template.

The project is at the initial setup stage. No application features have been implemented yet.

## 9. Planned Package Structure

The planned structure is:

isimm.ing12.logetdmobile
├── data
│   ├── remote
│   ├── dto
│   └── repository
├── navigation
├── ui
│   ├── screens
│   └── components
└── viewmodel

This structure may be adjusted if necessary, but avoid reorganizing the entire project without a clear reason.

## 10. Agent Working Rules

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

## 11. Git and Safety

Do not delete files or perform destructive modifications without authorization.

Do not commit, push or publish code unless explicitly requested.

Keep changes limited to the current task whenever possible.
