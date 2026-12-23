# Film Festival Submission Portal

Spring Boot REST API for the Lab 02 filmmaker and listing CRUD rubric, extended with the submission and jury workflow. Java 17, Spring Data JPA, H2 by default, PostgreSQL supported.

**Scope note:** JWT authentication, role and ownership enforcement, reviewer isolation, and the core festival workflow are implemented and tested. Posters are stored as screening/poster URLs; multipart upload storage is not included.

## Run locally

```powershell
mvn spring-boot:run
```

The file-backed H2 database persists under `./data`. Set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` to use PostgreSQL. Example URL: `jdbc:postgresql://localhost:5432/filmfestival`. The default submission deadline is `2099-12-31T23:59:59Z`; set `FESTIVAL_DEADLINE` to an ISO-8601 instant for your festival.

Register filmmakers at `POST /api/auth/register` and log in at `POST /api/auth/login`; both return a one-hour JWT. Send it in `Authorization: Bearer <token>`. Organizers provision jury accounts at `POST /api/auth/reviewers`. The local demo organizer is `organizer@example.test` / `ChangeMe123!`; override `ORGANIZER_EMAIL`, `ORGANIZER_PASSWORD`, and `JWT_SECRET` for deployment.

With Docker: `docker compose up --build`. The service listens on port 8080. H2 console is at `/h2-console` (JDBC URL `jdbc:h2:file:./data/filmfestival`).

## Lab 02 API

All writes accept JSON and reads/writes return DTOs, never persistence entities.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create filmmaker profile (201) |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Read profile |
| PUT/PATCH | `/api/profiles/{id}` | Replace / partially update profile |
| GET | `/api/profiles/search?tag=documentary` | Exact, case-insensitive tag search |
| POST | `/api/listings` | Create draft listing (201) |
| GET | `/api/listings` | List entries |
| GET | `/api/listings/{id}` | Read listing |
| PUT/PATCH | `/api/listings/{id}` | Replace / partially update draft |
| GET | `/api/listings/search?tag=short-film` | Exact, case-insensitive tag search |
| GET | `/api/listings/by-owner/{ownerId}` | Owner's listings (404 for unknown owner) |

Register and authenticate first. Use the returned JWT in the `Authorization` header for the resource requests:

```http
POST /api/auth/register
Content-Type: application/json
{"email":"mira@example.test","password":"FilmMakerPass123"}
```

Sample resource requests:

```http
POST /api/profiles
Content-Type: application/json
Authorization: Bearer <filmmaker-token>
{"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}

POST /api/listings
Content-Type: application/json
Authorization: Bearer <filmmaker-token>
{"title":"Night Market","synopsis":"Short documentary about an evening market","ownerId":1,"tags":["short-film"],"screeningUrl":"https://example.test/screening/night-market","posterUrl":"https://example.test/posters/night-market.jpg"}
```

PUT requires the complete editable representation. PATCH changes only non-null fields; omitted or explicit JSON `null` values are treated as unchanged. Send an empty array to clear tags. Tags match whole values case-insensitively. Duplicate profile email returns 409, invalid input 400, and missing records/owners 404.

## Festival workflow

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/listings/{id}/submit` | Submit a draft; subsequent entry edits are rejected |
| POST | `/api/organizer/listings/{id}/assignments` | Assign reviewer: `{"reviewerEmail":"jury@example.test"}` |
| GET | `/api/reviewer/assignments` | List authenticated reviewer's assignments |
| POST | `/api/assignments/{assignmentId}/score` | Score 1–10 with optional notes; reviewer identity comes from JWT |
| GET | `/api/organizer/listings/{id}/reviews` | Read scores and notes |
| POST | `/api/organizer/listings/{id}/shortlist` | Shortlist a submitted entry |
| POST | `/api/organizer/listings/{id}/publish` | Publish final decision: `{"selected":true}` |
| GET | `/api/filmmaker/listings/{id}/decision` | Read published decision as owner |
| GET | `/api/filmmaker/notifications` | Read authenticated filmmaker's notifications |

Assignments are unique by `(entry, reviewer email)`. Score range is 1–10. Publishing saves the decision and its unique notification in one transaction; retrying returns the original notification. Scores lock after publication. Decision is separate from Draft/Submitted/Shortlisted status.

## Verification / demo checklist

1. Create Mira Sen and Night Market using the requests above; check `GET /api/profiles/search?tag=DOCUMENTARY` and `GET /api/listings/search?tag=SHORT-FILM`.
2. PATCH a single profile field and confirm the remaining fields persist. Try duplicate email, invalid email, missing ID, and unknown owner lookups.
3. Submit the listing; confirm PATCH now returns 409. Assign the reviewer, score it, and read organizer reviews.
4. Confirm the filmmaker decision endpoint returns 404 before publication. Shortlist and publish selected; publish again and verify notification count stays one.
5. Check the reviewer assignment uniqueness conflict and score bounds (0 and 11).

Run automated verification with `mvn verify`. `FestivalWorkflowIntegrationTest` covers duplicate reviewer assignment conflicts, reviewer isolation, scoring, score freeze, unpublished-decision visibility, and repeated publication returning the same notification. A manual in-memory API smoke run also completed profile/listing creation, case-insensitive tag lookup, submission, scoring, and repeated publication.

## Current scope

The API enforces JWT roles, filmmaker ownership, reviewer assignment isolation, submission deadlines, score freeze, and atomic idempotent decision publication. Configure deployment secrets and a real festival deadline before hosting publicly.
