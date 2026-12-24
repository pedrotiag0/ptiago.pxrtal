# Stack

Versions checked on 2026-12-24.

| Layer | Choice | Version | Status |
| --- | --- | --- | --- |
| Frontend | React with TypeScript, built by Vite | React 19.3, Vite 8.4 | Both chosen |
| Backend | Java with Spring Boot | Java 25 (LTS), Spring Boot 4.2 | Chosen |
| Database | PostgreSQL | 19 | Chosen|
| Migrations | Flyway | the one Spring Boot manages | Chosen |
| Local setup | Docker Compose | current | Chosen |

## Why Spring Boot?

Even though it's more than a small portal needs, and a lighter framework would start faster and use less memory, deepening Spring knowledge is one of the goals, and the usual pieces are all here to practise: web, data, security and testing. Python, Rust, game dev get their turn in [[Project Ideas]].

## Details

- **Spring Boot 4.2** has free support until the end of 2027. It accepts Java 17 to 27, so Java 25 fits. Many tutorials still target version 3, so check which version an example uses.
- **PostgreSQL 19** came out in November 2026. If a tool or host does not support it yet, 18 is supported until November 2030 and would do just as well.
- **Flyway** keeps the database schema in versioned SQL files, so every environment is built the same way.
- **Docker Compose** can start with just PostgreSQL. The backend and frontend can run directly on the machine while developing.
- **One repository** for frontend and backend keeps a change to both in one commit.

## Leave out until needed

A state management library, a cache, GraphQL and server-side rendering. Server-side rendering is worth another look if search engine visibility matters.

## Sources

- [Spring Boot support dates](https://endoflife.date/spring-boot)
- [PostgreSQL versioning policy](https://www.postgresql.org/support/versioning)
- [Vite releases](https://vite.dev/releases)
