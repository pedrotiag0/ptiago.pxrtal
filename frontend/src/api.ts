export type Project = {
  slug: string
  title: string
  summary: string
  stage: 'IDEA' | 'IN_PROGRESS' | 'DONE' | 'PAUSED'
  imageUrl: string | null
}

export type ProjectDetails = Project & {
  description: string
  repoUrl: string | null
  demoUrl: string | null
}

async function getJson(path: string) {
  const response = await fetch(path)
  if (!response.ok) throw new Error(`GET ${path}: ${response.status}`)
  return response.json()
}

export const fetchProjects = (): Promise<Project[]> => getJson('/api/projects')

export const fetchProject = (slug: string): Promise<ProjectDetails> =>
  getJson(`/api/projects/${encodeURIComponent(slug)}`)
