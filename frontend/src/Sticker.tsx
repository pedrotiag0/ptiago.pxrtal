import type { Project } from './api'
import { stickerFor } from './stickers'

/** The shared transition name is what makes a sticker glide between the list and its page. */
export function Sticker({ project, className }: { project: Project; className?: string }) {
  return (
    <img
      className={className}
      src={stickerFor(project).image}
      alt=""
      draggable={false}
      style={{ viewTransitionName: `sticker-${CSS.escape(project.slug)}` }}
    />
  )
}
