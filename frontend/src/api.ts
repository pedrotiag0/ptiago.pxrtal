export type Project = {
  slug: string
  title: string
  summary: string
  stage: 'IDEA' | 'IN_PROGRESS' | 'DONE' | 'PAUSED'
  imageUrl: string | null
  tags: string[]
}

export type ProjectDetails = Project & {
  description: string
  repoUrl: string | null
  demoUrl: string | null
}

export type User = { username: string }

async function getJson(path: string) {
  const response = await fetch(path)
  if (!response.ok) throw new Error(`GET ${path}: ${response.status}`)
  return response.json()
}

export const fetchProjects = (): Promise<Project[]> => getJson('/api/projects')

export const fetchTags = (): Promise<string[]> => getJson('/api/tags')

export const fetchProject = (slug: string): Promise<ProjectDetails> =>
  getJson(`/api/projects/${encodeURIComponent(slug)}`)

/** The logged-in user, or undefined for a visitor. */
export async function fetchUser(): Promise<User | undefined> {
  const response = await fetch('/api/auth/me')
  if (response.status === 401) return undefined
  if (!response.ok) throw new Error(`GET /api/auth/me: ${response.status}`)
  return response.json()
}

/** Undefined when the username or password is wrong. */
export async function login(username: string, password: string): Promise<User | undefined> {
  const response = await post('/api/auth/login', new URLSearchParams({ username, password }))
  if (response.status === 401) return undefined
  if (!response.ok) throw new Error(`POST /api/auth/login: ${response.status}`)
  return fetchUser()
}

export async function logout() {
  const response = await post('/api/auth/logout')
  if (!response.ok) throw new Error(`POST /api/auth/logout: ${response.status}`)
}

/** Sends back the token from Spring's cookie, which proves that the request comes from this page. */
async function post(path: string, body?: URLSearchParams) {
  // Any answer from the backend sets the cookie, and logging out clears it
  if (!csrfToken()) await fetch('/api/auth/me')
  return fetch(path, { method: 'POST', body, headers: { 'X-XSRF-TOKEN': csrfToken() ?? '' } })
}

const csrfToken = () => /(?:^|; )XSRF-TOKEN=([^;]*)/.exec(document.cookie)?.[1]
