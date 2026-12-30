# FlowDesk – Architecture

## Overview

                         [ User ]
                            │  browser – session cookie only
                   ┌────────▼────────┐
                   │   flowdesk-ui   │  Vaadin · login · single entry point
                   └─┬─────┬─────┬──┬┘
          RestClient │     │     │  │  login + remember-me
     ┌───────────────▼┐ ┌──▼─────┴──┴───────┐ ┌────────────────┐ ┌──────────────┐
     │  case-service  │ │ analytics-service │ │  llm-service   │ │ user-service │
     │ cases          │◄┤ time per step     │ │ OpenRouter     │ │ users        │
     │ workflows      │ │ estimates         │ │ (stateless)    │ │ roles        │
     │ transitions    │ │ dashboard data    │ └────────────────┘ │ verify login │
     │ history        │ └─────────┬─────────┘                    └──────┬───────┘
     └───────┬────────┘           │                                     │
         [case_db]         [analytics_db]                           [user_db]

All databases are schemas in one MySQL server. Calls between services carry a JWT
created by flowdesk-ui after login.

## Services

| Service | Responsibility | Data | Port |
|---|---|---|---|
| flowdesk-ui | Vaadin UI, login and session, calls the other services | – | 8080 |
| case-service | Cases, case types, steps, transitions, history; enforces workflow rules | case_db | 8081 |
| analytics-service | Time per step, expected handling time, dashboard data | analytics_db | 8082 |
| llm-service | AI-generated output via OpenRouter | – | 8083 |
| user-service | Users, BCrypt-hashed passwords, roles; verifies credentials | user_db | 8084 |

## Principles
1. **One service – one database.** No service reads another service's database.
2. **case-service owns the history.** A status change and its history entry are
   saved in the same transaction (via `@EventListener`), so the history is always consistent.
3. **Only case-service enforces workflow rules.** Allowed transitions and roles are
   checked there, never only in the UI.
4. **llm-service is fully isolated.** It knows nothing about cases or databases –
   it receives input and returns output. Model and provider are configuration.
5. **No shared code modules.** Each service defines its own DTOs and HTTP clients.
   Some duplication, but zero dependencies between versions.
6. **Plain Spring Boot only.** No Spring Cloud. Every service uses tools built into
   Spring Boot, which keeps each `pom.xml` small.

## Authentication
- **Login:** flowdesk-ui sends username and password to `POST /api/v1/auth/verify`
  in user-service and gets the user's roles back.
- **Session:** Spring Security in flowdesk-ui keeps the user logged in, with
  remember-me until logout. The browser only holds `HttpOnly` cookies.
  When a remember-me cookie starts a new session, role and clearance are fetched
  again from user-service.
- **Service calls:** flowdesk-ui signs a short-lived JWT (username + roles) and sends
  it with every call. case-service verifies the token and reads the roles from it –
  it never calls user-service.
- **Provisioning:** users and roles are created by an administrator; there is no
  self-registration.

## Service communication
Services call each other over REST using Spring's `RestClient`. Each client reads
its base URL from configuration, with a local default:

    services.case.url: ${CASE_SERVICE_URL:http://localhost:8081}

- **Locally (IntelliJ):** the defaults point to `localhost`.
- **Docker Compose:** environment variables point to service names, e.g.
  `CASE_SERVICE_URL=http://case-service:8081`.

## Failure handling
Every outgoing call has a timeout. Failures are caught where the call is made:

| Service down | Behaviour |
|---|---|
| llm-service | AI features are skipped; case handling works as usual |
| analytics-service | Estimates and dashboard show "unavailable" |
| user-service | Nobody can log in or be remembered; existing sessions keep working |
| case-service | The UI shows an error message – core functionality is unavailable |

## Contracts (API v1)
| Service | Main endpoints |
|---|---|
| case-service | `GET/POST /api/v1/cases`, `GET /api/v1/cases/{id}`, `GET/POST /api/v1/cases/{id}/transitions`, `GET /api/v1/cases/{id}/history`, `GET /api/v1/case-types`, `GET /api/v1/history?caseTypeId=` |
| user-service | `POST /api/v1/auth/verify`, `GET /api/v1/users/{username}` |
| analytics-service | `GET /api/v1/step-times?caseTypeId=`; `/api/v1/estimates`, `/api/v1/dashboard` (planned) |
| llm-service | `POST /api/v1/...` (role to be decided) |

Breaking changes are introduced as `/api/v2` while `/v1` remains available.

## Version control
- **Monorepo**, one folder per service, each with its own `pom.xml` and version.
- **Tags per service:** `case-service/v1.2.0`, `user-service/v1.0.0`.
- **Branches:** one branch per story, one commit per subtask, merged with merge commits.
- **CI:** every pull request to `main` builds and tests all services and runs a
  Docker Compose smoke test; merging requires all checks to pass.

    FlowDesk/
    ├── flowdesk-ui/
    ├── case-service/
    ├── analytics-service/
    ├── llm-service/
    ├── user-service/
    ├── docker/mysql/init.sql
    ├── docker-compose.yml
    ├── .github/workflows/ci.yml
    └── docs/

## Technology
| Area | Choice |
|---|---|
| UI | Vaadin (new technology in this project) |
| Backend | Java 25, Spring Boot 4 |
| Service communication | Spring `RestClient` over REST |
| Authentication | Spring Security, remember-me, JWT between services |
| Database | MySQL (runtime), H2 (tests) |
| LLM | OpenRouter |
| Local deployment | Docker Compose |
| CI | GitHub Actions |
