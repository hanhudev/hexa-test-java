# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

**Build:**
```bash
mvn clean compile
mvn package
```

**Run the app (port 3000):**
```bash
mvn exec:java
# or after packaging:
java -jar target/hexa-test-java-1.0.0.jar
```

**No test suite is configured.** The `src/test/` directory exists but is empty.

## Architecture

Hexagonal Architecture (Ports & Adapters) with manual dependency injection — no Spring or external frameworks. The only dependency is the JDK's built-in `com.sun.net.httpserver`.

### Layer structure under `src/main/java/com/hexatest/`

| Package | Role |
|---|---|
| `core/domain/` | Immutable domain entities (`User`, `Task`) |
| `core/application/ports/input/` | Use-case interfaces (what callers can request) |
| `core/application/ports/output/` | Repository interfaces (what the core needs from infra) |
| `core/application/usecases/` | Business logic — implements input ports, uses output ports |
| `adapters/input/http/` | HTTP server setup (`HttpApp`), routing, JSON serialization |
| `adapters/input/http/controllers/` | Endpoint handlers: translate HTTP ↔ use-case calls |
| `adapters/output/repositories/` | In-memory `ArrayList`-backed repository implementations |
| `main/Main.java` | **Composition root** — the only place concrete classes are instantiated |

### Dependency rule
Dependencies point inward only: adapters → application → domain. The core never imports from adapters.

### Composition root pattern
`Main.java` wires everything manually in this order:
1. Repositories (output adapters)
2. Use cases (application core)
3. Controllers (input adapters)
4. `HttpApp` (HTTP server)

### API endpoints
- `GET  /users` — list all users
- `POST /users` — create user `{"name": "..."}`
- `GET  /tasks` — list all tasks
- `POST /tasks` — create task `{"title": "..."}`
- `PATCH /tasks/{taskId}/assign` — assign task `{"userId": "..."}`

JSON is parsed and serialized manually in `JsonSerializer.java` and the controllers — no Jackson/Gson.
