# FlowDesk – Architecture

## Overview

                    [ User ]
                       │
              ┌────────▼────────┐
              │   flowdesk-ui   │  Vaadin · authentication · single entry point
              └──┬─────┬─────┬──┘
      RestClient │     │     │
    ┌────────────▼┐ ┌──▼──────────────┐ ┌▼───────────────┐
    │ case-service│ │analytics-service│ │  llm-service   │
    │ cases       │ │ time per step   │ │ OpenRouter     │
    │ workflows   │◄┤ estimates       │ │ classification │
    │ roles       │ │ dashboard data  │ │ (stateless)    │
    │ history     │ └───────┬─────────┘ └────────────────┘
    └──────┬──────┘         │
       [case-db]      [analytics-db]

## Services

| Service | Responsibility | Data | Port |
|---|---|---|---|
| flowdesk-ui | Vaadin UI, authentication, calls the other services | – | 8080 |
| case-service | Cases, case types, steps, transitions, roles, history | case-db | 8081 |
| analytics-service | Time per step, expected handling time, dashboard data | analytics-db | 8082 |
| llm-service | Suggests case type and category from free text via OpenRouter | – | 8083 |

## Principles
1. **One service – one database.** No service reads another service's database.
2. **case-service owns the history.** A status change and its history entry are
   saved in the same transaction, so the history is always consistent.
3. **Only case-service enforces rules.** Allowed transitions and roles are
   checked there, never only in the UI.
4. **llm-service is fully isolated.** It knows nothing about cases, databases or
   other services – it receives text and returns a suggestion. Model, prompt and
   provider can be changed without touching anything else.
5. **No shared code modules.** Each service defines its own DTOs and HTTP
   clients. Some duplication, but zero dependencies between versions.
6. **Plain Spring Boot only.** No Spring Cloud dependencies. Every service
   uses tools built into Spring Boot, which keeps each `pom.xml` small and
   avoids version alignment between frameworks.

## Service communication
Services call each other over REST using Spring's built-in `RestClient`.
Each client reads its base URL from configuration, with a local default:

    services:
      case:
        url: ${CASE_SERVICE_URL:http://localhost:8081}

- **Locally (IntelliJ):** the defaults point to `localhost`.
- **Docker Compose:** environment variables point to service names,
  e.g. `CASE_SERVICE_URL=http://case-service:8081`. Compose resolves
  service names through its internal DNS.

## Failure handling
Every outgoing call has a timeout. Failures are caught and handled where the
call is made, so one service being down never takes the others with it:

| Service down | Behaviour |
|---|---|
| llm-service | The user selects case type and category manually. |
| analytics-service | Estimates and dashboard show "unavailable"; case handling works as usual. |
| case-service | The UI shows an error message – core functionality is unavailable. |

## Contracts (API v1)
| Service | Main endpoints |
|---|---|
| case-service | `/api/v1/cases`, `/api/v1/case-types`, `/api/v1/cases/{id}/transitions`, `/api/v1/history` |
| analytics-service | `/api/v1/estimates?caseType=&category=`, `/api/v1/dashboard` |
| llm-service | `POST /api/v1/classify` → `{ caseType, category, confidence }` |

Breaking changes are introduced as `/api/v2` while `/v1` remains available
until all callers have been updated.

## Analytics data flow
- **MVP:** analytics-service periodically fetches new history from
  case-service (pull) and computes statistics in its own database.
- **Later (Could):** case-service publishes events (e.g. `CaseTransitioned`)
  via a message broker – analytics-service subscribes.

## Version control
- **Monorepo**, one folder per service, each with its own `pom.xml` and
  version number.
- **Tags per service:** `case-service/v1.2.0`, `llm-service/v1.0.1`.
- **Branches:** `main` + short-lived feature branches prefixed by service,
  e.g. `feature/case-service-role-transitions`.

    FlowDesk/
    ├── flowdesk-ui/
    ├── case-service/
    ├── analytics-service/
    ├── llm-service/
    ├── docker-compose.yml
    └── docs/

## Technology
| Area | Choice |
|---|---|
| UI | Vaadin (new technology in this project) |
| Backend | Java, Spring Boot |
| Service communication | Spring `RestClient` over REST |
| Service addressing | Configured URLs + Docker Compose DNS |
| Database | PostgreSQL (runtime), H2 (tests) |
| LLM | OpenRouter |
| Local deployment | Docker Compose |

## Build order (follows MoSCoW)
1. case-service (cases, workflows, roles, history)
2. flowdesk-ui (case view, workflow administration)
3. analytics-service (time per step, estimates, dashboard)
4. llm-service (classification) + manual fallback in the UI
5. Could: event-based analytics, automation rules