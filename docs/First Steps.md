# First Steps

Each milestone ends with something that runs. The order is a suggestion.

## 0. Decide

- [x] Public or private, and who can log in: see [[Decisions]]
- [ ] Pick the first projects to show
- [ ] Sketch two screens on paper: the project list and the project page
- [ ] Trim [[Vision and Scope]] until version 1 feels small

## 1. Walking skeleton

The thinnest slice through every layer, with no login and no styling.

- [ ] Create `backend/` and `frontend/` in this repository
- [ ] Start PostgreSQL with Docker Compose
- [ ] Generate the Spring Boot app and connect it to the database
- [ ] Write the first Flyway migration: the `project` table and one sample row
- [ ] Serve `GET /api/projects`
- [ ] Show that list on a React page

## 2. Public pages

- [ ] Project page, opened by slug
- [ ] Tags, and filtering by tag
- [ ] Loading, empty and error states
- [ ] A look and feel I like

## 3. Admin

- [ ] Login and logout
- [ ] Create, edit, publish and delete projects
- [ ] Tests that an anonymous visitor can neither change anything nor see drafts

## 4. Finish version 1 locally

- [ ] GitHub Actions: build and test on every push
- [ ] Container images for backend and frontend
- [ ] Start the whole portal with one Docker Compose command
- [ ] Add the portal as its own first project

## 5. Later: put it on a VPS

Not needed for version 1. Also a chance to learn more Terraform and Ansible.

- [ ] Choose a VPS provider and a domain name
- [ ] Terraform: create the server, firewall and DNS records
- [ ] Ansible: secure the server, install Docker and deploy the portal
- [ ] HTTPS
- [ ] Database backups, with one restore actually tried
