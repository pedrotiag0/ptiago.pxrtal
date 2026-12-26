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

// shortcut: projects without an image share these dummies, drop them once each has its own sticker
export function stickerFor(project: { slug: string; imageUrl: string | null }) {
  if (project.imageUrl) return { image: project.imageUrl, color: '#cfc6f2' }
  const sum = [...project.slug].reduce((total, char) => total + char.charCodeAt(0), 0)
  return dummies[sum % dummies.length]
}
