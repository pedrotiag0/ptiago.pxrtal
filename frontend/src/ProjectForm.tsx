import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { fetchProject, saveProject } from './api'
import type { Project, ProjectDetails } from './api'
import { followLink, pathOf } from './navigation'
import { stages } from './stages'
import { stickerFor } from './stickers'

const slugOf = (title: string) =>
  title
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '')

type OnSave = (project: Project) => void

/** Loads the latest version first, so that an edit never starts from an old copy. */
export function EditPage({ slug, onSave }: { slug: string; onSave: OnSave }) {
  const [project, setProject] = useState<ProjectDetails>()
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    fetchProject(slug, true)
      .then(setProject)
      .catch((error) => {
        console.error(error)
        setFailed(true)
      })
  }, [slug])

  if (project) return <ProjectForm project={project} onSave={onSave} />
  return (
    <main className="message">
      <p role={failed ? 'alert' : undefined}>
        {failed ? 'Could not load this project.' : 'Loading…'}
      </p>
    </main>
  )
}

/** Adds a project, or edits the given one. */
export function ProjectForm({ project, onSave }: { project?: ProjectDetails; onSave: OnSave }) {
  const [title, setTitle] = useState(project?.title ?? '')
  const [ownSlug, setOwnSlug] = useState(project?.slug)
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const text = (name: string) => String(form.get(name)).trim()
    setSending(true)
    setError('')
    try {
      const sticker = form.get('sticker') as File
      const input = {
        title: text('title'),
        slug: text('slug'),
        summary: text('summary'),
        description: text('description'),
        stage: text('stage') as Project['stage'],
        published: form.has('published'),
        repoUrl: text('repoUrl') || null,
        demoUrl: text('demoUrl') || null,
        tags: text('tags')
          .split(',')
          .map((tag) => tag.trim())
          .filter(Boolean),
        sticker: sticker.size > 0 ? await sticker.text() : null,
        color: text('color'),
        version: project?.version,
      }
      const result = await saveProject(input, project?.slug)
      if (typeof result !== 'string') {
        onSave(result)
        return
      }
      setError(result)
    } catch (error) {
      console.error(error)
      setError('Could not save the project. Is the backend running?')
    }
    setSending(false)
  }

  return (
    <main className="form">
      <form onSubmit={submit}>
        <h1>{project ? 'Edit project' : 'Add a project'}</h1>
        <label>
          Title
          <input
            name="title"
            value={title}
            onChange={(event) => setTitle(event.target.value)}
            maxLength={100}
            required
          />
        </label>
        <label>
          Address, after /projects/
          <input
            name="slug"
            value={ownSlug ?? slugOf(title)}
            onChange={(event) => setOwnSlug(event.target.value)}
            maxLength={100}
            pattern="[a-z0-9]+(-[a-z0-9]+)*"
            title="Lowercase letters and digits, with single dashes between them"
            autoCapitalize="none"
            required
          />
        </label>
        <label>
          Summary
          <input name="summary" defaultValue={project?.summary} maxLength={200} required />
        </label>
        <label>
          Description (optional)
          <textarea
            name="description"
            defaultValue={project?.description}
            rows={4}
            maxLength={10000}
          />
        </label>
        <label>
          Stage
          <select name="stage" defaultValue={project?.stage}>
            {Object.entries(stages).map(([stage, name]) => (
              <option key={stage} value={stage}>
                {name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Tags, separated by commas (optional)
          <input
            name="tags"
            defaultValue={project?.tags.join(', ')}
            autoCapitalize="none"
            placeholder="java, spring"
          />
        </label>
        <label>
          Link to the code (optional)
          <input
            name="repoUrl"
            type="url"
            defaultValue={project?.repoUrl ?? ''}
            maxLength={500}
            placeholder="https://"
          />
        </label>
        <label>
          Link to the project (optional)
          <input
            name="demoUrl"
            type="url"
            defaultValue={project?.demoUrl ?? ''}
            maxLength={500}
            placeholder="https://"
          />
        </label>
        <label>
          {project?.stickerHash ? 'New sticker, to replace the current one' : 'Sticker, an SVG'} (optional)
          <input name="sticker" type="file" accept=".svg,image/svg+xml" />
        </label>
        <label>
          Colour of its button and highlights
          <input
            name="color"
            type="color"
            defaultValue={project ? stickerFor(project).color : '#cfc6f2'}
          />
        </label>
        <label className="check">
          <input name="published" type="checkbox" defaultChecked={project?.published ?? true} />
          Published, so visitors can see it
        </label>
        <p role="alert">{error}</p>
        <button disabled={sending}>{project ? 'Save changes' : 'Add project'}</button>
        <a href={project ? pathOf(project.slug) : '/'} onClick={followLink}>
          Cancel
        </a>
      </form>
    </main>
  )
}
