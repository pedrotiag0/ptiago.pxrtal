# Decisions

## Open

### 1. Which projects go in first?

**Suggested:** the portal itself, plus one or two that already exist.

- [ ] ptiago.pxrtal
- [ ] _add yours here_

### 2. Which VPS provider and domain?

Not needed yet. Decide at milestone 5 in [[First Steps]].

## Settled

| Date | Decision | Why |
| --- | --- | --- |
| 2026-12-24 | Plan before implementing | Agree on the scope first |
| 2026-12-24 | React for the frontend | My choice |
| 2026-12-24 | PostgreSQL for the database | My choice |
| 2026-12-24 | The site is public | It is meant to showcase projects |
| 2026-12-24 | Only I can log in | Keeps version 1 small |
| 2026-12-24 | Local development first, a VPS later | Hosting can wait, and is a chance to learn more Terraform and Ansible |
| 2026-12-26 | Backend packages by feature, then by layer inside each feature | Keeps a feature together, with its layers still separate |

Move an open question here once it is answered. Spring Boot is one "yes" away: see [[Stack]].
