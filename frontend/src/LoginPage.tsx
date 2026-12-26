import { useState } from 'react'
import type { FormEvent } from 'react'
import { login } from './api'
import type { User } from './api'
import { followLink, navigate } from './navigation'

export function LoginPage({ onLogin }: { onLogin: (user: User) => void }) {
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setSending(true)
    setError('')
    try {
      const user = await login(String(form.get('username')), String(form.get('password')))
      if (user) {
        onLogin(user)
        navigate('/', { replace: true })
        return
      }
      setError('Wrong username or password.')
    } catch (error) {
      console.error(error)
      setError('Could not log in. Is the backend running?')
    }
    setSending(false)
  }

  return (
    <main className="login">
      <form onSubmit={submit}>
        <h1>Log in</h1>
        <label>
          Username
          <input name="username" autoComplete="username" autoCapitalize="none" required />
        </label>
        <label>
          Password
          <input name="password" type="password" autoComplete="current-password" required />
        </label>
        <p role="alert">{error}</p>
        <button disabled={sending}>Log in</button>
        <a href="/" onClick={followLink}>
          See all projects
        </a>
      </form>
    </main>
  )
}
