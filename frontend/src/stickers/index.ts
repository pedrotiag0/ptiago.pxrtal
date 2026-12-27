import { stickerUrl } from '../api'
import type { Project } from '../api'
import door from './door.svg'
import handheld from './handheld.svg'
import puzzle from './puzzle.svg'
import server from './server.svg'
import snake from './snake.svg'

const dummies = [
  { image: server, color: '#7cc0ff' },
  { image: door, color: '#b3a1ff' },
  { image: snake, color: '#6fe39a' },
  { image: puzzle, color: '#ffd04d' },
  { image: handheld, color: '#ff95c5' },
]

// shortcut: projects without a sticker share these dummies, drop them once each has its own
export function stickerFor(project: Project) {
  const sum = [...project.slug].reduce((total, char) => total + char.charCodeAt(0), 0)
  const dummy = dummies[sum % dummies.length]
  return {
    image: project.stickerHash ? stickerUrl(project) : dummy.image,
    color: project.color ?? dummy.color,
  }
}
