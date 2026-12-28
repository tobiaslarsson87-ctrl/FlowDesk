# Decision Log

Technical and product decisions for FlowDesk – what was decided, why, and what was considered instead.
Newest decisions are added at the bottom.

| Date | Decision | Why | Alternatives considered |
|---|---|---|---|
| 2026-12-09 | Product: FlowDesk (configurable case management) combined with PaceTracker-style analytics | Approved by teacher; history from case handling doubles as data for estimates | PaceTracker alone (needed imported data), FlowDesk alone |
| 2026-12-09 | Vaadin is the new technology of the project | Server-side Java UI, ready-made business components | JavaFX desktop app, React frontend |
| 2026-12-09 | Four microservices in a monorepo, versioned per service with tags (`case-service/v1.0.0`) | Independent versioning and deployment of features | Modular monolith, one repo per service |
| 2026-12-09 | llm-service is fully isolated and stateless | Model, prompt and provider can change without touching other services | LLM calls directly in case- or analytics-service |
| 2026-12-09 | No API gateway | flowdesk-ui is already the single entry point | Spring Cloud Gateway |
| 2026-12-09 | No service discovery | Docker Compose provides DNS by service name; one instance per service | Spring Cloud Netflix Eureka |
| 2026-12-09 | Plain Spring Boot: `RestClient` for service calls, timeout + try/catch for fallback | Built into Spring, no extra dependencies or version alignment | Spring Cloud OpenFeign, Resilience4j |
| 2026-12-10 | MySQL as runtime database, H2 for tests | Already known – keeps Vaadin as the only new technology | PostgreSQL |
| 2026-12-10 | No CORS configuration | The browser only talks to flowdesk-ui; service calls are server-to-server | Opening CORS per service |
| 2026-12-10 | CSRF handled by Vaadin's built-in protection; cookies `HttpOnly`, `Secure`, `SameSite=Lax` | Cookie-based sessions need CSRF protection, Vaadin provides it | Disabling CSRF |
| 2026-12-10 | Session-based login with Spring Security remember-me | User stays logged in until logout; tokens never reach the browser | Keycloak, tokens in browser storage |
| 2026-12-13 | Maven wrapper pinned to 3.10.2 in all services | 3.10.3 breaks IntelliJ's Maven import | Bundled IntelliJ Maven |
| 2026-12-14 | Package by feature (`casehandling`, `casetype`, `workflow`, `history`, `common`) | Code is grouped by responsibility, not by layer | Package by layer |
| 2026-12-14 | REST maturity level 2, no HATEOAS | All clients are internal; allowed actions are exposed through their own endpoint | Spring HATEOAS |
| 2026-12-14 | No idempotency keys | Duplicates are prevented by `setDisableOnClick`, `@Version` and the transition engine | Idempotency-Key header |
| 2026-12-14 | `GenerationType.IDENTITY` for ids | Uses MySQL `AUTO_INCREMENT`, no sequence tables | `GenerationType.AUTO` |
| 2026-12-14 | Paginated case list returned as `PagedModel` | Stable JSON format, fits Vaadin's lazy loading | Plain list, `Page` |
| 2026-12-15 | Invalid reference in a request body → 400, unknown resource in the URL → 404 | 404 means the URL resource is missing; 400 means the request content is wrong | 404 for both |
| 2026-12-15 | Case type controls the workflow; categories are postponed | Categories are only needed when estimates need finer grouping | Category entity from the start |
| 2026-12-12 | Workflow rules are data, not code: system roles in code, workflow roles/steps/transitions in the database | Administrators define their own workflows without new releases | Hard-coded enums and `@PreAuthorize` |
| 2026-12-17 | History entries reference steps, not transitions | History is a log and must survive changes to the rules | Reference the `Transition` row |
| 2026-12-17 | History written through application events with `@EventListener` | Decouples services; runs in the same transaction, so case and history are saved together | Injecting HistoryEntryService into CaseService, `@TransactionalEventListener` |
| 2026-12-18 | Disallowed transition → 409 Conflict | The case and the step exist, but the current state does not allow the move | 400, 403 |
| 2026-12-20 | Allowed transitions through `GET /cases/{id}/transitions` instead of in `CaseResponse` | Avoids an extra query per case in the paginated list (N+1) | `allowedTransitions` field in every case response |
| 2026-12-21 | No self-registration | Users and roles are provisioned by an administrator, as IT manages access in a real organization | Register endpoint |
| 2026-12-21 | Workflow (git): one branch per story, one commit per subtask, merged with merge commits | Git history maps directly to Jira | Squash merges |
| 2026-12-23 | Users and authentication in a separate user-service (port 8084, `user_db`) | Identity is its own responsibility and keeps case-service focused on the workflow engine. Roles travel in the JWT, so case-service never calls user-service – only flowdesk-ui does, at login and when a remember-me cookie starts a new session. Replacing it with Keycloak later only affects this service | Users inside case-service |
| 2026-12-23 | Numeric clearance levels (0–5): each role has a level and each transition has a `requiredClearance` | One simple comparison (`clearance >= requiredClearance`); new roles need no changes to the transitions | A list of allowed roles per transition |
| 2026-12-26 | Remember-me (planned 2026-12-10) implemented with a signed cookie (365 days); role and clearance are fetched from user-service when a new session starts | Survives restarts without a database in flowdesk-ui; role changes take effect at the next session. Known limitation: a stolen cookie stays valid until it expires or the key is changed | Long session only, clearance stored in the cookie, persistent tokens in a database |
| 2026-12-28 | CSRF protection disabled in case-service, enabled in flowdesk-ui | flowdesk-ui acts as a Backend for Frontend: only it receives the session cookie. case-service uses no cookies and requires a Bearer token on every request | CSRF enabled in case-service (403 instead of 401 when the token is missing) |

## Open questions
- **Role of the LLM:** classification of new cases, or analysis of anomalies in step times (asynchronous)?
- **Seed data format:** move from `SampleData` to JSON files in `resources` (planned before the demo).
