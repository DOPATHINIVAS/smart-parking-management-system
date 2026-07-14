import { useEffect, useState } from 'react'
import { api } from '../api'
import { Banner, Plate } from './Shared'

const EMPTY = { vehicleNumber: '', ownerName: '', phoneNumber: '', vehicleType: 'Car' }

export default function Vehicles({ isAdmin }) {
  const [vehicles, setVehicles] = useState([])
  const [search, setSearch] = useState('')
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [ok, setOk] = useState('')
  const [busy, setBusy] = useState(false)

  async function load(query) {
    setError('')
    try {
      setVehicles(query ? await api.searchVehicles(query) : await api.getVehicles())
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [])

  async function handleRegister(e) {
    e.preventDefault()
    setError(''); setOk(''); setBusy(true)
    try {
      await api.registerVehicle(form)
      setOk(`Vehicle ${form.vehicleNumber} registered`)
      setForm(EMPTY)
      load(search)
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function handleDelete(id, number) {
    if (!confirm(`Remove vehicle ${number}?`)) return
    setError('')
    try {
      await api.deleteVehicle(id)
      load(search)
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Vehicles</h1>
          <div className="page-sub">
            {isAdmin ? 'Registry of vehicles authorized to check in' : 'Vehicles registered to your account'}
          </div>
        </div>
      </div>

      <Banner type="error" message={error} onClose={() => setError('')} />
      <Banner type="ok" message={ok} onClose={() => setOk('')} />

      <div className="panel">
        <div className="section-title">{isAdmin ? 'Register a vehicle' : 'Register your vehicle'}</div>
        <form onSubmit={handleRegister}>
          <div className="form-row">
            <div className="field">
              <label>Vehicle number</label>
              <input required placeholder="KA01AB1234" value={form.vehicleNumber}
                onChange={(e) => setForm({ ...form, vehicleNumber: e.target.value.toUpperCase() })} />
            </div>
            <div className="field">
              <label>Owner name</label>
              <input required placeholder="Jane Doe" value={form.ownerName}
                onChange={(e) => setForm({ ...form, ownerName: e.target.value })} />
            </div>
            <div className="field">
              <label>Phone number</label>
              <input placeholder="9999999999" value={form.phoneNumber}
                onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} />
            </div>
            <div className="field">
              <label>Vehicle type</label>
              <select value={form.vehicleType} onChange={(e) => setForm({ ...form, vehicleType: e.target.value })}>
                <option>Car</option>
                <option>Bike</option>
                <option>Truck</option>
                <option>Van</option>
              </select>
            </div>
          </div>
          <button className="btn btn-primary" disabled={busy}>
            {busy ? 'Registering…' : 'Register vehicle'}
          </button>
        </form>
      </div>

      <div className="panel">
        <div className="flex-between" style={{ marginBottom: 14 }}>
          <div className="section-title" style={{ margin: 0 }}>
            {isAdmin ? 'Registered vehicles' : 'Your vehicles'} <span className="count">{vehicles.length}</span>
          </div>
          {isAdmin && (
            <div className="gap-8">
              <input
                placeholder="Search vehicle #, owner, or phone…"
                value={search}
                onChange={(e) => { setSearch(e.target.value); load(e.target.value) }}
                style={{ border: '1.5px solid var(--concrete-line)', borderRadius: 6, padding: '7px 10px', fontSize: 13, minWidth: 220 }}
              />
            </div>
          )}
        </div>
        <table className="data">
          <thead>
            <tr>
              <th>Vehicle</th>
              <th>Owner</th>
              <th>Phone</th>
              <th>Type</th>
              {isAdmin && <th>Account</th>}
              <th></th>
            </tr>
          </thead>
          <tbody>
            {vehicles.length === 0 && (
              <tr className="empty-row"><td colSpan={isAdmin ? 6 : 5}>No vehicles registered yet.</td></tr>
            )}
            {vehicles.map((v) => (
              <tr key={v.vehicleId}>
                <td><Plate number={v.vehicleNumber} /></td>
                <td>{v.ownerName}</td>
                <td className="mono muted">{v.phoneNumber || '—'}</td>
                <td className="mono">{v.vehicleType}</td>
                {isAdmin && <td className="mono muted">{v.ownerUsername || '— (walk-in)'}</td>}
                <td>
                  <button className="btn btn-danger btn-sm" onClick={() => handleDelete(v.vehicleId, v.vehicleNumber)}>
                    Remove
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
