import { useEffect, useState } from 'react'
import type { MouseEvent } from 'react'
import { flushSync } from 'react-dom'

export const pathOf = (slug: string) => `/projects/${encodeURIComponent(slug)}`

/** The chosen tags live in the address, so they survive opening and closing a project. */
export const searchFor = (tags: string[]) =>
  tags.length > 0 ? `?${new URLSearchParams(tags.map((tag) => ['tag', tag]))}` : ''

type Options = { replace?: boolean; alongside?: () => void }

/** `alongside` changes other state in the same step, so that both are animated as one. */
export function navigate(path: string, { replace = false, alongside }: Options = {}) {
  if (replace) history.replaceState(null, '', path)
  else history.pushState(null, '', path)
  dispatchEvent(new PopStateEvent('popstate', { state: alongside }))
}

/** Handles plain clicks, and leaves "open in a new tab" and the like to the browser. */
export function followLink(event: MouseEvent<HTMLAnchorElement>, replace = false) {
  if (event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
  event.preventDefault()
  navigate(event.currentTarget.pathname + event.currentTarget.search, { replace })
}

/** The current address. Changes are animated by the browser: see ::view-transition in App.css. */
export function useAddress() {
  const [href, setHref] = useState(location.href)

  useEffect(() => {
    const update = ({ state }: PopStateEvent) => {
      const apply = () => {
        setHref(location.href)
        if (typeof state === 'function') state()
      }
      if (document.startViewTransition) document.startViewTransition(() => flushSync(apply))
      else apply()
    }
    addEventListener('popstate', update)
    return () => removeEventListener('popstate', update)
  }, [])

  return new URL(href)
}
