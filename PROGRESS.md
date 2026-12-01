# LogEtdMobile — Development Progress

## Project Status

- Project: LogEtdMobile
- Status: Backend integration started — auth contract aligned + real listings feed
- Android development: Kotlin + Jetpack Compose (MVVM + Repository)
- Backend: existing Spring Boot REST API (`/api/v1/...`)
- Database: PostgreSQL (backend-managed) + Room SQLite (local client persistence)
- Current implementation stage:
  - Login/Register DTOs now match the backend contract exactly.
  - Registration collects `phone`, `email`, `password`, `fullName` (prénom + nom) and `role`, then logs in automatically to obtain the JWT.
  - JWT session persisted in DataStore (`SessionManager`), injected by `AuthInterceptor`.
  - Tenant Home + listing detail now read the **real published listings** from `GET /api/v1/listings` and `GET /api/v1/listings/{id}`.
  - Base URL configurable without editing Kotlin code (`backend.baseUrl` in `local.properties`).

---

## 1. Backend contracts verified

Checked directly against the backend source and a running instance on `127.0.0.1:8082`.

### `POST /api/v1/auth/register`

- Request: `{ "phone", "email", "password", "fullName", "role" }`, `role` ∈ `TENANT` / `OWNER`.
- Validation: valid email with a dotted domain, password 8–72 chars with lowercase, uppercase, digit and symbol, no spaces.
- Success: `201 Created` with `{ id, phone, email, fullName, role, status }`. **No token is returned.**
- Errors: `400 VALIDATION_ERROR`, `409 EMAIL_ALREADY_USED`, `409 PHONE_ALREADY_USED`.

### `POST /api/v1/auth/login`

- Request: `{ "identifier", "password" }` — `identifier` = email **or** phone.
- Success: `200 OK` with `{ accessToken, refreshToken, tokenType, expiresIn, user }`.
- Errors: `401 INVALID_CREDENTIALS`, `403 ACCOUNT_NOT_ACTIVE`.

### `GET /api/v1/listings`

- Public, no Bearer required.
- Query params: `city`, `district`, `budgetMin`, `budgetMax` (millimes), `genderRule`, `furnished`, `chargesIncluded`, `internetIncluded`, `page`, `size` (max 50).
- Success: `{ content: [ListingSummaryDTO], page, size, totalElements, totalPages }`.
- `monthlyCostFromMillimes` is the cheapest **real** monthly cost of the listing (TND = millimes / 1000).
- Verified live: `200 OK`, `totalElements = 4` published listings at the time of writing.

### `GET /api/v1/listings/{id}`

- Public for `PUBLISHED` listings; returns `ListingResponse` with photos, places and real costs.

### Error body

`{ "code", "message", "details", "timestamp" }` — parsed by `ApiErrorParser` and shown in the UI instead of a generic message.

---

## 2. Completed tasks in this iteration

### Authentication

- `RegisterRequest` now sends `phone`, `email`, `password`, `fullName`, `role` (removed `firstName`/`lastName` from the payload).
- `RegisterResponse` and `UserDto` now mirror `UserResponse` (`id`, `phone`, `email`, `fullName`, `role`, `status`).
- `LoginResponse` now includes `expiresIn`.
- `AuthRepository` parses backend error messages and distinguishes network failures.
- `RegisterViewModel`:
  - new phone field;
  - frontend validation identical to backend rules (email with dotted domain, password 8–72 with complexity, phone 8–20 chars);
  - after `201 Created`, calls login automatically and saves the JWT session;
  - if automatic login fails, the account is still created and the user is sent to the login screen with a clear message.
- `SessionManager` now stores `fullName` and `phone`; `isLoggedIn` requires a real access token (no more fake session after registration).
- `RegisterScreen` exposes the phone field and a password requirements hint.
- Backend role selection remains restricted to `TENANT` / `OWNER` (no `ADMIN` from the app).

### Network configuration

- `app/build.gradle.kts` resolves `BACKEND_BASE_URL` in this order:
  1. `backend.baseUrl` in `local.properties` (not versioned);
  2. `BACKEND_BASE_URL` environment variable;
  3. default `http://10.0.2.2:8082/` (Android emulator → host machine).
- `ApiConstants.BASE_URL` reads `BuildConfig.BACKEND_BASE_URL`; no more hard-coded LAN IP in Kotlin.
- Cleartext HTTP remains enabled for local development in `AndroidManifest.xml`.

### Listings API layer

- New DTOs: `ListingSummaryDto`, `ListingSearchResponseDto`, `PlaceSummaryDto`, `ListingDetailDto`, `PhotoDto`, `PlaceResponseDto`.
- New `ListingApiService` with `GET /api/v1/listings` and `GET /api/v1/listings/{id}`.
- New `ListingRepository` mapping millimes → TND and converting HTTP errors to readable messages.
- New `ListingsViewModel` and `ListingDetailViewModel`.
- New mapping `ListingSummaryDto/ListingDetailDto → AccommodationItem`; unknown backend values are left empty, never invented.
- Tenant Home now displays real published listings with loading / error / retry / empty states.
- Listing detail fetches the backend listing, shows real description, features and places (rent, charges, real cost).
- Removed invented rating, “Disponible” badge and fake “Proximité universitaire” text from the detail screen when no backend data exists.

### Documentation

- `PROGRESS.md` updated with the verified contracts and the next migration steps.

---

## 3. How to connect the app to the backend

### 1. Start the backend

The Spring Boot API must listen on port `8082` and accept connections from the emulator/device:

```powershell
cd C:\Users\pc\OneDrive\Desktop\ProjetWebMobile\backendWeb\logEtd
.\mvnw.cmd spring-boot:run
```

Default Spring Boot binding listens on all interfaces, so `10.0.2.2:8082` from the emulator reaches the host.

### 2. Android emulator (same PC)

No change needed: the default is `http://10.0.2.2:8082/`.

### 3. Physical phone (same Wi-Fi)

Add this line to `D:\LogEtdMobile\local.properties` (never commit this file):

```properties
backend.baseUrl=http://<PC_LAN_IP>:8082/
```

Find the PC IP with `ipconfig` (IPv4 of the Wi-Fi adapter). Allow Java/port 8082 through Windows Firewall, and make sure the phone is on the same network.

### 4. Rebuild after changing the URL

```powershell
cd D:\LogEtdMobile
.\gradlew.bat :app:assembleDebug
```

`BuildConfig.BACKEND_BASE_URL` is generated at build time, so a Gradle sync/rebuild is required.

---

## 4. Files created or modified

| File | Action | Description |
|------|------|------|
| `app/build.gradle.kts` | Modified | Resolves `backend.baseUrl`, generates `BuildConfig.BACKEND_BASE_URL`. |
| `data/remote/ApiConstants.kt` | Modified | Uses `BuildConfig.BACKEND_BASE_URL`. |
| `data/remote/ApiErrorParser.kt` | Created | Parses `{ code, message, details, timestamp }`. |
| `data/remote/ListingApiService.kt` | Created | Public listings endpoints. |
| `data/dto/LoginResponse.kt` | Modified | Added `expiresIn`. |
| `data/dto/UserDto.kt` | Modified | Matches `UserResponse` (`phone`, `fullName`, `status`). |
| `data/dto/RegisterRequest.kt` | Modified | `phone`, `email`, `password`, `fullName`, `role`. |
| `data/dto/RegisterResponse.kt` | Modified | Matches `UserResponse` (no token). |
| `data/dto/ListingDtos.kt` | Created | Listing search/detail DTOs. |
| `data/local/UserSession.kt` | Modified | Added `phone`, `fullName`. |
| `data/local/SessionManager.kt` | Modified | Stores phone/fullName; requires a token to be logged in. |
| `data/model/AccommodationItem.kt` | Modified | Optional backend fields (`photoUrl`, `city`, `district`, `places`, …). |
| `data/model/ListingMappers.kt` | Created | Backend DTO → UI model, millimes → TND. |
| `data/repository/AuthRepository.kt` | Modified | New register signature + backend error parsing. |
| `data/repository/ListingRepository.kt` | Created | Listings search and detail. |
| `viewmodel/RegisterViewModel.kt` | Modified | Phone, backend validation rules, auto-login after registration. |
| `viewmodel/ListingsViewModel.kt` | Created | Home listings state. |
| `viewmodel/ListingDetailViewModel.kt` | Created | Listing detail state. |
| `ui/screens/RegisterScreen.kt` | Modified | Phone field, password hint, post-registration flow. |
| `ui/screens/TenantHomeScreen.kt` | Modified | Real backend listings + loading/error/retry. |
| `ui/screens/AccommodationDetailScreen.kt` | Modified | Backend detail, real places, no invented content. |
| `ui/components/AccommodationCard.kt` | Modified | Hides rating/type/price when the backend has no value. |
| `PROGRESS.md` | Modified | This document. |

---

## 5. Dependencies

No new dependency was added. Existing stack used: Retrofit, OkHttp, Kotlinx Serialization, DataStore, Room, Navigation Compose, Lifecycle ViewModel Compose.

> Next UI iteration: add **Coil** (`io.coil-kt:coil-compose`) to display `photoUrl`; the backend photo route is protected and must be fetched with the Bearer token before rendering.

---

## 6. Tests and build status

- Backend live checks:
  - `GET http://127.0.0.1:8082/api/v1/listings?page=0&size=1` → `200`, 4 published listings.
  - `POST /api/v1/auth/login` with invalid credentials → `401 INVALID_CREDENTIALS` with the standard error body.
- Android build: **`.\gradlew.bat :app:assembleDebug` — see final result in section 7.**
- No instrumented test was run against a device/emulator in this iteration.

---

## 7. Problems and decisions

- **Registration returns no token** (backend `201 UserResponse`). Decision: register then immediately log in with the same credentials.
- **Passwords**: existing accounts may have weaker passwords; complexity is enforced only at registration, and login accepts any existing password.
- **Base URL**: moving from the hard-coded `172.20.10.2` to `BuildConfig` avoids breaking the app when the network changes.
- **No invented data**: ratings, listing type and “availability” are not exposed by the backend search projection, so they are hidden instead of faked.
- **Remaining mock screens**: Search, Favorites, Bookings, Owner screens still use local Room/mock data; they are the next migration targets.

---

## 7b. Visual parity with the web (Rimberio theme)

- `Color.kt` and `Theme.kt` now use the web palette (black marble `#151616`, gold `#D6A64C`, white), with dark theme by default and a matching light theme.
- Dynamic color is disabled so the brand palette is preserved on Android 12+.
- All screens inherit the new colors via `MaterialTheme.colorScheme`.

## 8. Additional progress (visits, bookings, favorites, photos)

### Visits
- Added DTOs `CreateVisitRequest`, `VisitDto`, `VisitPageDto`, `VisitProofRequestDto`.
- Added `BookingApiService` endpoints: list/request/confirm/proof visits.
- `BookingRepository` exposes `listVisits`, `requestVisit`, `confirmVisit`, `submitVisitProof`.
- `VisitRequestScreen` now loads the real backend listing and submits `POST /api/v1/visits` with an ISO instant (`scheduledAt`).
- Removed the unsupported local `message` field (backend contract has none).

### Bookings
- Added DTOs `CreateBookingRequest`, `BookingDto`, `BookingPageDto`.
- `BookingRepository` exposes `listBookings`, `requestBooking`, and owner transitions (`accept`, `deposit-pending`, `confirm`).
- `BookingRequestScreen` now loads the real backend listing, lets the user pick a real `placeId`, and submits `POST /api/v1/bookings`.
- `TenantBookingsScreen` now reads visits and bookings from the backend and enriches listing titles via `GET /api/v1/listings/{id}`.

### Favorites
- Added `FavoriteDto`, `FavoriteIdRequest` and `AccountApiService` (`GET/POST/DELETE /api/v1/me/favorites`).
- `FavoritesRepository` is now backend-backed: `favoriteIds`/`favorites` flows refreshed from the server, toggles call the backend.
- `TenantFavoritesScreen` renders real favorited listings from `FavoriteResponse.listing`.

### Photos
- Added Coil (`coil-compose`) and an `ImageLoaderFactory` on `LogEtdApplication` using an OkHttp client that sends the Bearer token only to `/api/v1/...`.
- `AuthInterceptor` now attaches the token only when the request path starts with `/api/v1/`.
- `AccommodationCard` and `AccommodationDetailScreen` render `photoUrl` via `AsyncImage` when present.

### Security
- `AuthInterceptor` enforces the rule that Bearer tokens are sent only to `/api/v1/...` (never to static assets, OSM tiles or Ollama).

## 8c. Owner flows migrated to backend

- `OwnerListingRegistry` (DataStore) keeps the ids returned by `POST /api/v1/listings`.
- `OwnerAccommodationsScreen` now reads listings from the backend by id.
- `OwnerAccommodationFormScreen` creates a listing via `POST /api/v1/listings` and registers its id.
- `OwnerPhotosScreen` uploads photos via `POST /api/v1/listings/{id}/photos` (multipart).
- `OwnerPlaceScreen` adds a place via `POST /api/v1/listings/{id}/places`.
- `OwnerRequestsScreen` reads visits/bookings from the backend and allows confirm/accept/deposit/confirm actions.

## 8b. Additional progress (theme, report, messages, payments)

### Visual parity
- Applied the Rimberio theme (black marble / gold / white) to `Color.kt` and `Theme.kt`.

### Report
- `ReportRepository` + `POST /api/v1/reports`; "Signaler cette annonce" dialog on the detail screen.

### Messaging
- `MessagingRepository` + `GET/POST /api/v1/messages`; `MessagesScreen` with history and send; wired from booking cards.

### Payments
- `PaymentRepository` + multipart declare / confirm / list by booking; `PaymentsScreen` with proof picker; wired from booking cards.

## 9. Next tasks

1. Migrate `TenantSearchScreen` to `GET /api/v1/listings` with server-side filters (`city`, `district`, `budgetMin/Max`, `furnished`, `internetIncluded`). (done — see screen)
2. Load listing photos via protected `/api/v1/listings/{id}/photos/{photoId}` (done via Coil).
3. Wire visits (done), bookings (done), favorites (done).
4. Wire payments, messages, reports using verified contracts.
5. Wire owner listing creation: `POST /api/v1/listings`, multipart photos, `POST /api/v1/listings/{id}/places`.
6. Run a real emulator/device smoke test: register → auto-login → listings → detail → visit → booking.
7. Update `PROGRESS.md` after each task; do not commit/push.

## 10. Instructions for the next AI agent

- Read `AGENTS.md` before making changes.
- Inspect the source before assuming a task is not implemented.
- Verify every API/DTO against `backendWeb/logEtd/docs/05-api/API_ENDPOINTS.md` and the backend Java sources.
- Keep the shared backend as the only data source for new features; local Room is for client persistence only.
- Never commit `local.properties`, credentials or admin bootstrap values.
- Update this file after each completed task with actual build/test results.
2. Load listing photos with Coil through the protected `/api/v1/listings/{id}/photos/{photoId}` route (Bearer only for `api/v1`).
3. Wire visits: `POST /api/v1/visits`, `GET /api/v1/visits`, `POST /api/v1/visits/{id}/confirm`, `POST /api/v1/visits/{id}/proof`.
4. Wire bookings: `GET /api/v1/bookings`, `POST /api/v1/bookings`, owner transitions.
5. Wire payments, messages and reports; do not invent endpoints.
6. Owner listing creation: `POST /api/v1/listings` + `POST /api/v1/listings/{id}/photos` (multipart) + `POST /api/v1/listings/{id}/places`.
7. Add a real device/emulator smoke test for register → login → listings.

---

## 9. Instructions for the next AI agent

- Read `AGENTS.md` before making changes.
- Inspect the source before assuming a task is not implemented.
- Verify every API/DTO against `backendWeb/logEtd/docs/05-api/API_ENDPOINTS.md` and the backend Java sources.
- Keep the shared backend as the only data source for new features; local Room is for client persistence only.
- Never commit `local.properties`, credentials or admin bootstrap values.
- Update this file after each completed task with actual build/test results.
