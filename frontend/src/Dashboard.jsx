import { useEffect, useState } from 'react'
import { api, postJson } from './api'

function todayInIndia() {
  return new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' })
}

function formatDate(date) {
  return new Date(`${date}T00:00`).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })
}

function fetchProblems() {
  return Promise.all([api('/problems/due'), api('/problems')])
    .then(([due, all]) => ({ due, all }))
}

function ProblemRow({ problem, children }) {
  return (
    <li className="row">
      <div>
        {problem.url
          ? <a href={problem.url} target="_blank" rel="noreferrer">{problem.title}</a>
          : <span>{problem.title}</span>}
        <span className={`tag ${problem.difficulty.toLowerCase()}`}>
          {problem.difficulty.toLowerCase()}
        </span>
      </div>
      {children}
    </li>
  )
}

export default function Dashboard({ onExpired }) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    fetchProblems()
      .then(setData)
      .catch(() => setError('Could not load your problems. Please refresh.'))
  }, [])

  async function run(action) {
    setError('')
    setBusy(true)
    try {
      await action()
      setData(await fetchProblems())
      return true
    } catch (err) {
      if (err.status === 401) onExpired()
      else if (err.status === 400) setError('Please check the details and try again.')
      else setError('Something went wrong. Please try again.')
      return false
    } finally {
      setBusy(false)
    }
  }

  async function addProblem(event) {
    event.preventDefault()
    const form = event.currentTarget
    const values = Object.fromEntries(new FormData(form))
    const saved = await run(() => postJson('/problems', { ...values, url: values.url || null }))
    if (saved) form.reset()
  }

  if (!data) return <p className={error ? 'error' : 'muted'}>{error || 'Loading...'}</p>

  return (
    <>
      {error && <p className="error" role="alert">{error}</p>}

      <section className="card">
        <h2>Due today ({data.due.length})</h2>
        {data.due.length === 0 && <p className="muted">Nothing due. You are all caught up.</p>}
        <ul>
          {data.due.map((problem) => (
            <ProblemRow key={problem.id} problem={problem}>
              <button disabled={busy}
                onClick={() => run(() => api(`/problems/${problem.id}/revise`, { method: 'POST' }))}>
                Revised
              </button>
            </ProblemRow>
          ))}
        </ul>
      </section>

      <form className="card" onSubmit={addProblem}>
        <h2>Log a problem</h2>
        <label>
          Title
          <input name="title" required maxLength={200} placeholder="Two Sum" />
        </label>
        <label>
          Link (optional)
          <input name="url" type="url" pattern="https?://.+" maxLength={500}
            placeholder="https://leetcode.com/problems/two-sum/" />
        </label>
        <div className="pair">
          <label>
            Difficulty
            <select name="difficulty" defaultValue="MEDIUM">
              <option value="EASY">Easy</option>
              <option value="MEDIUM">Medium</option>
              <option value="HARD">Hard</option>
            </select>
          </label>
          <label>
            Solved on
            <input name="solvedOn" type="date" required
              defaultValue={todayInIndia()} max={todayInIndia()} />
          </label>
        </div>
        <button type="submit" disabled={busy}>Add problem</button>
      </form>

      <section className="card">
        <h2>All problems ({data.all.length})</h2>
        {data.all.length === 0 && <p className="muted">Log your first problem above.</p>}
        <ul>
          {data.all.map((problem) => (
            <ProblemRow key={problem.id} problem={problem}>
              <span className="muted">Next: {formatDate(problem.nextRevisionOn)}</span>
            </ProblemRow>
          ))}
        </ul>
      </section>
    </>
  )
}
