import { useState } from 'react'
import { api, setSession } from '../api'
import { Banner } from './Shared'
import ParkingBackdrop from './ParkingBackdrop'

export default function Login({ onAuthed, goToSignup }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError(''); setBusy(true)
    try {
      const session = await api.login({ username: username.trim(), password })
      setSession(session)
      onAuthed(session)
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth-shell">
      <ParkingBackdrop variant="auth" />
      <div className="auth-card">
        <div className="auth-brand">
          <div className="auth-brand-mark">SPM<span>S</span></div>
          <div className="auth-brand-sub">Smart Parking Management System</div>
        </div>

        <Banner type="error" message={error} onClose={() => setError('')} />

        <form onSubmit={handleSubmit}>
          <div className="auth-field">
            <label>Username</label>
            <input required autoFocus value={username}
              onChange={(e) => setUsername(e.target.value)} placeholder="jane.doe" />
          </div>
          <div className="auth-field">
            <label>Password</label>
            <input required type="password" value={password}
              onChange={(e) => setPassword(e.target.value)} placeholder="••••••••" />
          </div>
          <button className="btn btn-primary auth-submit" disabled={busy}>
            {busy ? 'Signing in…' : 'Log in'}
          </button>
        </form>

        <div className="auth-switch">
          New vehicle owner?{' '}
          <button type="button" onClick={goToSignup}>Create an account</button>
        </div>

        <div className="auth-role-hint">
          Vehicle owners: sign up above.<br />
          Parking staff: log in with the admin account issued to you.
        </div>
      </div>
    </div>
  )
}
