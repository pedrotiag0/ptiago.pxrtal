# Vision and Scope

## Vision

One place on the web that shows my projects: what each one is, what it is built with, and where to try it or read the code.

The portal is itself the first project, so building it in a classical way (frontend, API, database) is part of the point.

## Version 1

A public site where only I can log in. It runs on my machine for now, and moves to a server later. See [[Decisions]].

**A visitor can**

- see a list of published projects
- filter the list by tag, such as `python` or `rust`
- open a project page with a description, tags and links

**I can**

- log in
- add, edit, publish, unpublish and delete projects


## Later, maybe

- Hosting on a VPS, set up with Terraform and Ansible
- Image uploads (version 1 can use an image URL)
- Live status for each project, such as whether its demo is up
- Pull stars, languages or last commit from GitHub
- Play browser games inside the portal
- Accounts for other people, with comments or likes

## Not in version 1

- Public sign-up
- Microservices, Kubernetes or message queues
