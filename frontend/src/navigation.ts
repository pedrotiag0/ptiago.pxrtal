import { useEffect, useState } from 'react'
import type { MouseEvent } from 'react'
import { flushSync } from 'react-dom'

export const pathOf = (slug: string) => `/projects/${encodeURIComponent(slug)}`

export function navigate(path: string, { replace = false } = {}) {
  if (replace) history.replaceState(null, '', path)
  else history.pushState(null, '', path)
  dispatchEvent(new PopStateEvent('popstate'))
}

/** Handles plain clicks, and leaves "open in a new tab" and the like to the browser. */
export function followLink(event: MouseEvent<HTMLAnchorElement>, replace = false) {
  if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
  event.preventDefault()
  navigate(event.currentTarget.pathname, { replace })
}

/** The current path. Changes are animated by the browser: see ::view-transition in App.css. */
export function usePath() {
  const [path, setPath] = useState(location.pathname)

  useEffect(() => {
    const update = () => {
      const apply = () => setPath(location.pathname)
      if (document.startViewTransition) document.startViewTransition(() => flushSync(apply))
      else apply()
    }
    addEventListener('popstate', update)
    return () => removeEventListener('popstate', update)
  }, [])

  return path
}
