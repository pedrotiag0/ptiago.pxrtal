import { useEffect, useRef, useState } from 'react'
import type { CSSProperties } from 'react'
import { fetchProject } from './api'
import type { Project, ProjectDetails } from './api'
import { followLink, navigate, pathOf } from './navigation'
import { Sticker } from './Sticker'
import { stickerFor } from './stickers'

const stages = { IDEA: 'Idea', IN_PROGRESS: 'In progress', DONE: 'Done', PAUSED: 'Paused' }

type Props = { project: Project; previous?: Project; next?: Project }

/** An open project. The list already has the title and sticker, so only the rest is loaded. */
export function ProjectPage({ project, previous, next }: Props) {
  const [details, setDetails] = useState<ProjectDetails>()
  const [failed, setFailed] = useState(false)
  const panel = useRef<HTMLElement>(null)

  useEffect(() => {
    panel.current?.focus()
    fetchProject(project.slug)
      .then(setDetails)
      .catch((error) => {
        console.error(error)
        setFailed(true)
      })
  }, [project.slug])

  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
      if (event.key === 'Escape') navigate('/')
      if (event.key === 'ArrowLeft' && previous) navigate(pathOf(previous.slug), { replace: true })
      if (event.key === 'ArrowRight' && next) navigate(pathOf(next.slug), { replace: true })
    }
    addEventListener('keydown', onKey)
    return () => removeEventListener('keydown', onKey)
  }, [previous, next])

  return (
    <main className="open" style={{ '--accent': stickerFor(project).color } as CSSProperties}>
      <div className="stage">
        {previous && previous !== next && <Sticker project={previous} className="ghost" />}
        <Sticker project={project} className="hero" />
        {next && <Sticker project={next} className="ghost" />}
        {previous && next && (
          <nav aria-label="Projects">
            <a
              href={pathOf(previous.slug)}
              onClick={(event) => followLink(event, true)}
              aria-label={`Previous project: ${previous.title}`}
            >
              <svg viewBox="0 0 20 20" aria-hidden="true">
                <path d="M12.5 4l-6 6 6 6" />
              </svg>
            </a>
            <a
              href={pathOf(next.slug)}
              onClick={(event) => followLink(event, true)}
              aria-label={`Next project: ${next.title}`}
            >
              <svg viewBox="0 0 20 20" aria-hidden="true">
                <path d="M7.5 4l6 6-6 6" />
              </svg>
            </a>
          </nav>
        )}
      </div>

      <section className="panel" aria-labelledby="project-title" tabIndex={-1} ref={panel}>
        <a className="close" href="/" onClick={followLink} aria-label="Close">
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path d="M4 4l12 12M16 4L4 16" />
          </svg>
        </a>
        <h1 id="project-title">{project.title}</h1>
        <p>{project.summary}</p>
        {/* shortcut: shown as plain text, render the Markdown once a description uses it */}
        {details?.description && <p className="description">{details.description}</p>}
        <dl>
          <dt>Stage</dt>
          <dd>{stages[project.stage]}</dd>
        </dl>
        {failed && <p role="alert">Could not load the rest of this project.</p>}
        <div className="links">
          {details?.demoUrl && <OutsideLink href={details.demoUrl}>Open project</OutsideLink>}
          {details?.repoUrl && <OutsideLink href={details.repoUrl}>View code</OutsideLink>}
        </div>
      </section>
    </main>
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
