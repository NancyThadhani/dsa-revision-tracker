import { useState } from 'react'
import { api, postJson } from './api'

const MESSAGES = {
  400: 'Enter a valid email and a password of 8 to 72 characters.',
  401: 'Wrong email or password.',
  429: 'Too many attempts. Please try again in 15 minutes.',
  409: 'That email already has an account. Try logging in.',
}

export default function AuthForm({ onLogin }) {
  const [isSignup, setIsSignup] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      if (isSignup) await postJson('/auth/signup', { email, password })
      await api('/auth/login', {
        method: 'POST',
        body: new URLSearchParams({ email, password }),
      })
      onLogin(await api('/auth/me'))
    } catch (err) {
      setError(MESSAGES[err.status] ?? 'Something went wrong. Please try again.')
      setBusy(false)
    }
  }

  return (
    <main className="auth">
      <h1>DSA Revision Tracker</h1>
      <p className="muted">Solve it once. Remember it for the interview.</p>
      <form className="card" onSubmit={handleSubmit}>
        <h2>{isSignup ? 'Create your account' : 'Log in'}</h2>
        <label>
          Email
          <input type="email" autoComplete="email" required value={email}
            onChange={(e) => setEmail(e.target.value)} />
        </label>
        <label>
          Password
          <input type="password" required minLength={isSignup ? 8 : undefined} maxLength={72}
            autoComplete={isSignup ? 'new-password' : 'current-password'} value={password}
            onChange={(e) => setPassword(e.target.value)} />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Please wait...' : isSignup ? 'Sign up' : 'Log in'}
        </button>
        <button type="button" className="link"
          onClick={() => { setIsSignup(!isSignup); setError('') }}>
          {isSignup ? 'Already have an account? Log in' : 'New here? Create an account'}
        </button>
      </form>
    </main>
  )
}

