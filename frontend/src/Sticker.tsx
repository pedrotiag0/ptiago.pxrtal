import type { CSSProperties } from 'react'
import type { Project } from './api'
import { stickerFor } from './stickers'

type Props = { project: Project; className?: string; distance?: number }

/** The shared transition name is what makes a sticker glide between the list and its page. */
export function Sticker({ project, className = '', distance }: Props) {
  return (
    <img
      className={`${className} ${project.published ? '' : 'draft'}`}
      src={stickerFor(project).image}
      alt=""
      draggable={false}
      style={
        {
          viewTransitionName: `sticker-${CSS.escape(project.slug)}`,
          '--distance': distance,
        } as CSSProperties
      }
    />
  )
}
