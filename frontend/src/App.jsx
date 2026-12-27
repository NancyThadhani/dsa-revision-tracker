import { useEffect, useState } from 'react'
import { api } from './api'
import AuthForm from './AuthForm'
import Dashboard from './Dashboard'

export default function App() {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api('/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  async function logout() {
    await api('/auth/logout', { method: 'POST' })
    setUser(null)
  }

  if (loading) return <main className="auth"><p className="muted">Loading...</p></main>
  if (!user) return <AuthForm onLogin={setUser} />

  return (
    <main className="page">
      <header>
        <h1>DSA Revision Tracker</h1>
        <button className="link" onClick={logout}>Log out</button>
      </header>
      <p className="muted">Logged in as {user.email}</p>
      <Dashboard onExpired={() => setUser(null)} />
    </main>
  )
}
