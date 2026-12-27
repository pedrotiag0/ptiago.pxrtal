import { useEffect, useRef, useState } from 'react'
import type { CSSProperties } from 'react'
import { deleteProject, fetchProject } from './api'
import type { Project, ProjectDetails } from './api'
import { followLink, navigate, pathOf } from './navigation'
import { stages } from './stages'
import { Sticker } from './Sticker'
import { stickerFor } from './stickers'

type Props = { project: Project; row: Project[]; search: string; admin: boolean; onDelete: () => void }

/** An open project. The list already has the title and sticker, so only the rest is loaded. */
export function ProjectPage({ project, row, search, admin, onDelete }: Props) {
  const index = row.indexOf(project)
  const previous = row[index - 1]
  const next = row[index + 1]
  const [details, setDetails] = useState<ProjectDetails>()
  const [failed, setFailed] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [deleteError, setDeleteError] = useState('')
  const panel = useRef<HTMLElement>(null)

  useEffect(() => {
    panel.current?.focus()
    fetchProject(project.slug, admin)
      .then(setDetails)
      .catch((error) => {
        console.error(error)
        setFailed(true)
      })
  }, [project.slug, admin])

  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
      if (event.key === 'Escape') navigate(`/${search}`)
      const to = { ArrowLeft: previous, ArrowRight: next }[event.key]
      if (to) navigate(pathOf(to.slug) + search, { replace: true })
    }
    addEventListener('keydown', onKey)
    return () => removeEventListener('keydown', onKey)
  }, [previous, next, search])

  async function remove() {
    if (!confirm(`Delete ${project.title}? This cannot be undone.`)) return
    setDeleting(true)
    setDeleteError('')
    try {
      const refusal = await deleteProject(project.slug)
      if (refusal === undefined) return onDelete()
      setDeleteError(refusal)
    } catch (error) {
      console.error(error)
      setDeleteError('Could not delete the project. Is the backend running?')
    }
    setDeleting(false)
  }

  return (
    <main className="open" style={{ '--accent': stickerFor(project).color } as CSSProperties}>
      <div className="stage">
        {/* The whole row is here, mostly out of view, so that every sticker has a place to slide to */}
        {row.map((other, i) => (
          <Sticker
            key={other.slug}
            project={other}
            className={i === index ? 'hero' : i < index ? 'ghost before' : 'ghost'}
            distance={Math.abs(i - index)}
          />
        ))}
        {(previous || next) && (
          <nav aria-label="Projects">
            <Arrow label="Previous project" to={previous} search={search} path="M12.5 4l-6 6 6 6" />
            <Arrow label="Next project" to={next} search={search} path="M7.5 4l6 6-6 6" />
          </nav>
        )}
      </div>

      <section className="panel" aria-labelledby="project-title" tabIndex={-1} ref={panel}>
        <a className="close" href={`/${search}`} onClick={followLink} aria-label="Close">
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path d="M4 4l12 12M16 4L4 16" />
          </svg>
        </a>
        <h1 id="project-title">{project.title}</h1>
        <p>{project.summary}</p>
        {/* shortcut: shown as plain text, render the Markdown once a description uses it */}
        {details?.description && <p className="description">{details.description}</p>}
        <dl>
          {!project.published && (
            <div>
              <dt>Draft</dt>
              <dd>Only you can see it</dd>
            </div>
          )}
          <div>
            <dt>Stage</dt>
            <dd>{stages[project.stage]}</dd>
          </div>
          {project.tags.length > 0 && (
            <div>
              <dt>Tags</dt>
              <dd>{project.tags.join(', ')}</dd>
            </div>
          )}
        </dl>
        {failed && <p role="alert">Could not load the rest of this project.</p>}
        <div className="links">
          {details?.demoUrl && <OutsideLink href={details.demoUrl}>Open project</OutsideLink>}
          {details?.repoUrl && <OutsideLink href={details.repoUrl}>View code</OutsideLink>}
        </div>
        {admin && (
          <div className="manage">
            <a href={`${pathOf(project.slug)}/edit`} onClick={followLink}>
              Edit project
            </a>
            <button className="delete" onClick={remove} disabled={deleting}>
              Delete project
            </button>
          </div>
        )}
        {deleteError && <p role="alert">{deleteError}</p>}
      </section>
    </main>
  )
}

type ArrowProps = { label: string; to?: Project; search: string; path: string }

/** At either end of the row the arrow stays in place, dimmed and without a link. */
function Arrow({ label, to, search, path }: ArrowProps) {
  return (
    <a
      href={to && pathOf(to.slug) + search}
      onClick={to && ((event) => followLink(event, true))}
      aria-label={to ? `${label}: ${to.title}` : label}
      aria-disabled={!to}
      role="link"
    >
      <svg viewBox="0 0 20 20" aria-hidden="true">
        <path d={path} />
      </svg>
    </a>
  )
}

function OutsideLink({ href, children }: { href: string; children: string }) {
  return (
    <a href={href} target="_blank" rel="noopener">
      {children}
      <svg viewBox="0 0 20 20" aria-hidden="true">
        <path d="M5 15L15 5M7 5h8v8" />
      </svg>
    </a>
  )
}
