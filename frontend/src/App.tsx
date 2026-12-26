import { useEffect, useRef, useState } from 'react'
import './App.css'
import { fetchProjects } from './api'
import type { Project } from './api'
import { followLink, pathOf, usePath } from './navigation'
import { ProjectPage } from './ProjectPage'
import { Sticker } from './Sticker'

function App() {
  const path = usePath()
  const [projects, setProjects] = useState<Project[]>()
  const [failed, setFailed] = useState(false)
  const lastOpen = useRef<string>(undefined)

  useEffect(() => {
    fetchProjects()
      .then(setProjects)
      .catch((error) => {
        console.error(error)
        setFailed(true)
      })
  }, [])

  const index = projects?.findIndex((project) => pathOf(project.slug) === path) ?? -1
  const open = projects?.[index]

  useEffect(() => {
    document.title = open ? `${open.title} · ptiago.pxrtal` : 'ptiago.pxrtal'
    if (open) lastOpen.current = pathOf(open.slug)
    // Closing a project puts keyboard users back on the sticker they came from
    else document.querySelector<HTMLElement>(`a[href="${lastOpen.current}"]`)?.focus()
  }, [open])

  if (failed) return <Message role="alert">Could not load the projects.</Message>
  if (!projects) return <Message>Loading…</Message>
  if (open) {
    const beside = (by: number) =>
      projects.length > 1 ? projects.at((index + by) % projects.length) : undefined
    return <ProjectPage key={open.slug} project={open} previous={beside(-1)} next={beside(1)} />
  }
  if (path !== '/')
    return (
      <Message>
        There is nothing here.{' '}
        <a href="/" onClick={followLink}>
          See all projects
        </a>
      </Message>
    )

  return (
    <div className="home">
      <main>
        <h1 className="visually-hidden">Projects</h1>
        {projects.length === 0 && <p>No projects yet.</p>}
        <ul>
          {projects.map((project) => (
            <li key={project.slug}>
              <a href={pathOf(project.slug)} onClick={followLink}>
                <Sticker project={project} />
                <span>{project.title}</span>
              </a>
            </li>
          ))}
        </ul>
      </main>
      <footer>
        <strong>ptiago.pxrtal</strong>
        <a href="https://github.com/pedrotiag0" target="_blank" rel="noopener">
          GitHub
        </a>
      </footer>
    </div>
  )
}

function Message({ role, children }: { role?: string; children: React.ReactNode }) {
  return (
    <main className="message">
      <p role={role}>{children}</p>
    </main>
  )
}

export default App
