export type Project = {
  slug: string
  title: string
  summary: string
  stage: 'IDEA' | 'IN_PROGRESS' | 'DONE' | 'PAUSED'
  published: boolean
  /** Changes with the sticker, and is null without one. */
  stickerHash: string | null
  color: string | null
  tags: string[]
}

export type ProjectDetails = Project & {
  description: string
  repoUrl: string | null
  demoUrl: string | null
  /** Sent back with an edit, so that an outdated copy cannot overwrite a newer one. */
  version: number
}

/** A new project has no version yet. */
export type ProjectInput = Omit<ProjectDetails, 'stickerHash' | 'version'> & {
  version?: number
  /** The SVG itself, or null to keep the current one. */
  sticker: string | null
}

export type User = { username: string }

async function getJson(path: string) {
  const response = await fetch(path)
  if (!response.ok) throw new Error(`GET ${path}: ${response.status}`)
  return response.json()
}

/** Only the admin addresses include drafts, and they only answer the logged-in owner. */
const projectsPath = (admin: boolean) => (admin ? '/api/admin/projects' : '/api/projects')

export const stickerUrl = ({ slug, published, stickerHash }: Project) =>
  `${projectsPath(!published)}/${encodeURIComponent(slug)}/sticker?v=${stickerHash}`

export const fetchProjects = (admin: boolean): Promise<Project[]> => getJson(projectsPath(admin))

export const fetchProject = (slug: string, admin: boolean): Promise<ProjectDetails> =>
  getJson(`${projectsPath(admin)}/${encodeURIComponent(slug)}`)

/** The logged-in user, or null for a visitor. */
export async function fetchUser(): Promise<User | null> {
  const response = await fetch('/api/auth/me')
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`GET /api/auth/me: ${response.status}`)
  return response.json()
}

/** The logged-in user, or the reason why the login was refused. */
export async function login(username: string, password: string): Promise<User | string> {
  const response = await post('/api/auth/login', new URLSearchParams({ username, password }))
  if (response.status === 401) return 'Wrong username or password.'
  if (response.status === 429) return 'Too many attempts. Try again in 15 minutes.'
  if (!response.ok) throw new Error(`POST /api/auth/login: ${response.status}`)
  const user = await fetchUser()
  if (!user) throw new Error('Logged in, but the session was not kept')
  return user
}

export async function logout() {
  const response = await post('/api/auth/logout')
  if (!response.ok) throw new Error(`POST /api/auth/logout: ${response.status}`)
}

/** Adds a project, or edits the one at `slug`. The result is the saved project, or why it was refused. */
export async function saveProject(project: ProjectInput, slug?: string): Promise<Project | string> {
  const json = new Blob([JSON.stringify(project)], { type: 'application/json' })
  const response = slug
    ? await send('PUT', `/api/admin/projects/${encodeURIComponent(slug)}`, json)
    : await post('/api/admin/projects', json)
  if (response.status === 400) return 'Something is not valid. A sticker must be an SVG of up to 200 KB, without scripts or a DOCTYPE.'
  if (response.status === 401) return 'You are logged out. Log in from another tab, then try again.'
  if (response.status === 404) return 'This project was deleted in the meantime.'
  if (response.status === 409) return 'Another project already has this address.'
  if (response.status === 412) return 'This project was changed in the meantime. Reload to see the latest version.'
  if (!response.ok) throw new Error(`Saving the project: ${response.status}`)
  return response.json()
}

/** Undefined once the project is gone, or the reason why it is not. */
export async function deleteProject(slug: string): Promise<string | undefined> {
  const path = `/api/admin/projects/${encodeURIComponent(slug)}`
  const response = await send('DELETE', path)
  if (response.status === 401) return 'You are logged out. Log in from another tab, then try again.'
  // 404: already deleted, for example from another tab
  if (!response.ok && response.status !== 404) throw new Error(`DELETE ${path}: ${response.status}`)
}

const post = (path: string, body?: URLSearchParams | Blob) => send('POST', path, body)

/** Sends back the token from Spring's cookie, which proves that the request comes from this page. */
async function send(method: string, path: string, body?: URLSearchParams | Blob) {
  // Any answer from the backend sets the cookie, and logging out clears it
  if (!csrfToken()) await fetch('/api/auth/me')
  return fetch(path, { method, body, headers: { 'X-XSRF-TOKEN': csrfToken() ?? '' } })
}

const csrfToken = () => /(?:^|; )XSRF-TOKEN=([^;]*)/.exec(document.cookie)?.[1]
