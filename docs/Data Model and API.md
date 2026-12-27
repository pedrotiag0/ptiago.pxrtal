# Data Model and API

A sketch to argue with. Field names are guesses until the first migration.

## Tables

```mermaid
erDiagram
    PROJECT ||--o{ PROJECT_TAG : has
    TAG ||--o{ PROJECT_TAG : labels

    PROJECT {
        uuid id PK
        text slug UK
        text title
        text summary
        text description
        text stage
        boolean published
        text repo_url
        text demo_url
        text sticker
        text color
        timestamptz created_at
        timestamptz updated_at
    }
    TAG {
        bigint id PK
        text name UK
    }
    PROJECT_TAG {
        uuid project_id FK
        bigint tag_id FK
    }
    APP_USER {
        bigint id PK
        text username UK
        text password_hash
        text role
        timestamptz created_at
    }
```

- `slug` is the readable part of the address, as in `/projects/ptiago-pxrtal`.
- `stage` is one of `IDEA`, `IN_PROGRESS`, `DONE` or `PAUSED`. It is separate from `published`, so an unfinished project can still be shown.
- `description` holds Markdown.
- The user table is called `app_user` because `user` is a reserved word in PostgreSQL.
- In version 1, `app_user` has one row: me. Projects have no owner column until someone else can add them.

## Endpoints

| Method | Path | Who | Purpose |
| --- | --- | --- | --- |
| GET | `/api/projects?tag=rust` | Anyone | List published projects |
| GET | `/api/projects/{slug}` | Anyone | One published project |
| GET | `/api/tags` | Anyone | Tags for the filter |
| POST | `/api/auth/login` | Anyone | Log in |
| POST | `/api/auth/logout` | Me | Log out |
| GET | `/api/auth/me` | Me | Who is logged in |
| GET | `/api/admin/projects` | Me | List all projects, drafts included |
| GET | `/api/admin/projects/{id}` | Me | One project, to edit it |
| POST | `/api/admin/projects` | Me | Create |
| PUT | `/api/admin/projects/{id}` | Me | Update, including publish |
| DELETE | `/api/admin/projects/{id}` | Me | Delete |

There are no user management endpoints in version 1. The first account can be created at startup from environment variables.

## Login

Suggested: Spring Security with a session cookie, not JWTs. With one frontend on the same domain as the API, a session is simpler, logging out really ends it, and no token is stored in browser JavaScript. It does need CSRF protection, which Spring Security provides.

Never commit the password or its hash. This repository is public.
