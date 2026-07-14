import { useState } from 'react'
import { api, setSession } from '../api'
import { Banner } from './Shared'
import ParkingBackdrop from './ParkingBackdrop'

const EMPTY = { username: '', password: '', fullName: '', phoneNumber: '' }

export default function Signup({ onAuthed, goToLogin }) {
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError(''); setBusy(true)
    try {
      const session = await api.signup({
        ...form,
        username: form.username.trim(),
      })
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
          <div className="auth-brand-sub">Create your vehicle owner account</div>
        </div>

        <Banner type="error" message={error} onClose={() => setError('')} />

        <form onSubmit={handleSubmit}>
          <div className="auth-field">
            <label>Full name</label>
            <input required autoFocus value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })} placeholder="Jane Doe" />
          </div>
          <div className="auth-field">
            <label>Username</label>
            <input required value={form.username}
              onChange={(e) => setForm({ ...form, username: e.target.value })} placeholder="jane.doe" />
          </div>
          <div className="auth-field">
            <label>Phone number</label>
            <input value={form.phoneNumber}
              onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} placeholder="9999999999" />
          </div>
          <div className="auth-field">
            <label>Password</label>
            <input required type="password" minLength={6} value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="At least 6 characters" />
          </div>
          <button className="btn btn-primary auth-submit" disabled={busy}>
            {busy ? 'Creating account…' : 'Create account'}
          </button>
        </form>

        <div className="auth-switch">
          Already have an account?{' '}
          <button type="button" onClick={goToLogin}>Log in</button>
        </div>
      </div>
    </div>
  )
}
