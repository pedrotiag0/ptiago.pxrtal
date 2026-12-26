import { useEffect, useRef, useState } from 'react'
import './App.css'
import { fetchProjects, fetchTags, fetchUser, logout } from './api'
import type { Project, User } from './api'
import { LoginPage } from './LoginPage'
import { followLink, pathOf, searchFor, useAddress } from './navigation'
import { ProjectPage } from './ProjectPage'
import { Sticker } from './Sticker'

function App() {
  const { pathname, search, searchParams } = useAddress()
  const selected = searchParams.getAll('tag')
  const [projects, setProjects] = useState<Project[]>()
  const [tags, setTags] = useState<string[]>([])
  const [user, setUser] = useState<User>()
  const [failed, setFailed] = useState(false)
  const lastOpen = useRef<string>(undefined)

  useEffect(() => {
    fetchProjects()
      .then(setProjects)
      .catch((error) => {
        console.error(error)
        setFailed(true)
      })
    // Without its tags the page still works, only unfiltered
    fetchTags().then(setTags).catch(console.error)
    fetchUser().then(setUser).catch(console.error)
  }, [])

  const open = projects?.find((project) => pathOf(project.slug) === pathname)

  useEffect(() => {
    document.title = open ? `${open.title} · ptiago.pxrtal` : 'ptiago.pxrtal'
    if (open) lastOpen.current = pathOf(open.slug) + search
    // Closing a project puts keyboard users back on the sticker they came from
    else if (lastOpen.current) {
      document.querySelector<HTMLElement>(`a[href="${CSS.escape(lastOpen.current)}"]`)?.focus()
      lastOpen.current = undefined
    }
  }, [open, search])

  if (pathname === '/login' && !user) return <LoginPage onLogin={setUser} />
  if (failed) return <Message role="alert">Could not load the projects.</Message>
  if (!projects) return <Message>Loading…</Message>

  const tagged = projects.filter((project) => selected.every((tag) => project.tags.includes(tag)))
  if (open) {
    const row = tagged.includes(open) ? tagged : projects
    const index = row.indexOf(open)
    return (
      <ProjectPage
        key={open.slug}
        project={open}
        previous={row[index - 1]}
        next={row[index + 1]}
        search={search}
      />
    )
  }
  if (pathname === '/login')
    return (
      <Message>
        You are logged in as {user?.username}.{' '}
        <a href="/" onClick={followLink}>
          See all projects
        </a>
      </Message>
    )
  if (pathname !== '/')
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
      {tags.length > 0 && (
        <nav className="tags" aria-label="Filter by tag">
          <a href="/" onClick={followLink} aria-current={selected.length === 0 || undefined}>
            All
          </a>
          {tags.map((tag) => {
            const isSelected = selected.includes(tag)
            const toggled = isSelected
              ? selected.filter((other) => other !== tag)
              : [...selected, tag]
            return (
              <a
                key={tag}
                href={`/${searchFor(toggled)}`}
                onClick={followLink}
                aria-current={isSelected || undefined}
              >
                {tag}
              </a>
            )
          })}
        </nav>
      )}
      <main>
        <h1 className="visually-hidden">Projects</h1>
        {projects.length === 0 && <p>No projects yet.</p>}
        {projects.length > 0 && tagged.length === 0 && (
          <p role="status">
            No projects tagged {selected.join(' and ')}.{' '}
            <a href="/" onClick={followLink}>
              See all projects
            </a>
          </p>
        )}
        <ul>
          {tagged.map((project) => (
            <li key={project.slug}>
              <a href={pathOf(project.slug) + search} onClick={followLink}>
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
        {user && (
          <button onClick={() => logout().then(() => setUser(undefined), console.error)}>
            Log out
          </button>
        )}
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
