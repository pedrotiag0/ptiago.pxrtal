import { useEffect, useRef, useState } from 'react'
import './App.css'
import { fetchProjects, fetchUser, logout } from './api'
import type { Project, User } from './api'
import { LoginPage } from './LoginPage'
import { followLink, navigate, pathOf, searchFor, useAddress } from './navigation'
import { EditPage, ProjectForm } from './ProjectForm'
import { ProjectPage } from './ProjectPage'
import { Sticker } from './Sticker'

function App() {
  const { pathname, search, searchParams } = useAddress()
  const selected = searchParams.getAll('tag')
  const [projects, setProjects] = useState<Project[]>()
  const [user, setUser] = useState<User | null>() // null for a visitor, undefined until we know
  const [failed, setFailed] = useState(false)
  const lastOpen = useRef<string>(undefined)

  useEffect(() => {
    fetchUser()
      .then(setUser)
      .catch((error) => {
        console.error(error)
        setUser(null)
      })
  }, [])

  // Again after logging in or out, because only the owner gets the drafts
  useEffect(() => {
    if (user === undefined) return
    let outdated = false
    fetchProjects(user !== null)
      .then((projects) => {
        if (!outdated) setProjects(projects)
      })
      .catch((error) => {
        console.error(error)
        if (!outdated) setFailed(true)
      })
    return () => {
      outdated = true
    }
  }, [user])

  const isForm = pathname === '/add' || /^\/projects\/[^/]+\/edit$/.test(pathname)
  const editing = projects?.find((project) => `${pathOf(project.slug)}/edit` === pathname)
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

  if (pathname === '/login' && !user)
    return (
      <LoginPage
        onLogin={(user) => {
          setUser(user)
          navigate('/', { replace: true })
        }}
      />
    )
  // Logging in here leads straight to the form
  if (isForm && user === null) return <LoginPage onLogin={setUser} />
  if (failed) return <Message role="alert">Could not load the projects.</Message>
  if (!projects || (isForm && !user)) return <Message>Loading…</Message>

  const openWith = (project: Project, projects: Project[]) =>
    navigate(pathOf(project.slug), { replace: true, alongside: () => setProjects(projects) })

  if (pathname === '/add')
    return (
      <ProjectForm onSave={(added) => openWith(added, [added, ...projects])} />
    )
  if (editing)
    return (
      <EditPage
        slug={editing.slug}
        onSave={(edited) =>
          openWith(
            edited,
            projects.map((project) => (project === editing ? edited : project)),
          )
        }
      />
    )

  const tagged = projects.filter((project) => selected.every((tag) => project.tags.includes(tag)))
  if (open) {
    const removeOpen = () => {
      const alongside = () => setProjects(projects.filter((project) => project !== open))
      navigate(`/${search}`, { replace: true, alongside })
    }
    return (
      <ProjectPage
        key={open.slug}
        project={open}
        row={tagged.includes(open) ? tagged : projects}
        search={search}
        admin={!!user}
        onDelete={removeOpen}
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

  const tags = [...new Set(projects.flatMap((project) => project.tags))].sort()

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
                <span>
                  {project.title}
                  {!project.published && ' (draft)'}
                </span>
              </a>
            </li>
          ))}
        </ul>
      </main>
      <footer>
        <strong>ptiago.pxrtal</strong>
        <div>
          <a href="https://github.com/pedrotiag0" target="_blank" rel="noopener">
            GitHub
          </a>
          <a href="https://www.linkedin.com/in/pedrot-marques/" target="_blank" rel="noopener">
            LinkedIn
          </a>
        </div>
        {user && (
          <button onClick={() => logout().then(() => setUser(null), console.error)}>
            Log out
          </button>
        )}
        {user === null && (
          <a href="/login" onClick={followLink}>
            Log in
          </a>
        )}
      </footer>
      {user && (
        <a className="add" href="/add" onClick={followLink}>
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path d="M10 4v12M4 10h12" />
          </svg>
          Add
        </a>
      )}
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
