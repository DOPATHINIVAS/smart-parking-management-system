import { useEffect, useState } from 'react'
import { api } from '../api'
import { Banner, Plate, StatusBadge, fmtDateTime } from './Shared'

export default function Bookings({ isAdmin }) {
  const [bookings, setBookings] = useState([])
  const [vehicles, setVehicles] = useState([])
  const [slots, setSlots] = useState([])
  const [vehicleId, setVehicleId] = useState('')
  const [slotId, setSlotId] = useState('')
  const [error, setError] = useState('')
  const [ok, setOk] = useState('')
  const [busy, setBusy] = useState(false)

  async function load() {
    setError('')
    try {
      const [b, v, s] = await Promise.all([api.getBookings(), api.getVehicles(), api.getAvailableSlots()])
      setBookings(b); setVehicles(v); setSlots(s)
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [])

  async function handleCreate(e) {
    e.preventDefault()
    setError(''); setOk(''); setBusy(true)
    try {
      const created = await api.createBooking({ vehicleId: Number(vehicleId), slotId: Number(slotId) })
      setOk(`Booking #${created.bookingId} confirmed for slot ${created.slotNumber}`)
      setVehicleId(''); setSlotId('')
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function handleCancel(id) {
    if (!confirm(`Cancel booking #${id}?`)) return
    setError('')
    try {
      await api.cancelBooking(id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  async function handleExtend(id) {
    setError('')
    try {
      await api.extendBooking(id, 30)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  async function showQr(id) {
    setError('')
    try {
      const url = await api.getBookingQrUrl(id)
      window.open(url, '_blank')
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Bookings</h1>
          <div className="page-sub">Advance slot reservations</div>
        </div>
      </div>

      <Banner type="error" message={error} onClose={() => setError('')} />
      <Banner type="ok" message={ok} onClose={() => setOk('')} />

      <div className="panel">
        <div className="section-title">New booking</div>
        <form onSubmit={handleCreate}>
          <div className="form-row">
            <div className="field">
              <label>Vehicle</label>
              <select required value={vehicleId} onChange={(e) => setVehicleId(e.target.value)}>
                <option value="">Select vehicle…</option>
                {vehicles.map((v) => (
                  <option key={v.vehicleId} value={v.vehicleId}>{v.vehicleNumber} — {v.ownerName}</option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Slot</label>
              <select required value={slotId} onChange={(e) => setSlotId(e.target.value)}>
                <option value="">Select available slot…</option>
                {slots.map((s) => (
                  <option key={s.slotId} value={s.slotId}>{s.slotNumber} · {s.slotType}</option>
                ))}
              </select>
            </div>
          </div>
          <button className="btn btn-primary" disabled={busy}>{busy ? 'Booking…' : 'Reserve slot'}</button>
        </form>
      </div>

      <div className="panel">
        <div className="section-title">
          {isAdmin ? 'All bookings' : 'Your bookings'} <span className="count">{bookings.length}</span>
        </div>
        <table className="data">
          <thead>
            <tr>
              <th>#</th>
              <th>Vehicle</th>
              <th>Slot</th>
              <th>Booked at</th>
              <th>Expires</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {bookings.length === 0 && (
              <tr className="empty-row"><td colSpan={7}>No bookings yet.</td></tr>
            )}
            {bookings.map((b) => (
              <tr key={b.bookingId}>
                <td className="mono muted">#{b.bookingId}</td>
                <td><Plate number={b.vehicleNumber} /></td>
                <td className="mono">{b.slotNumber}</td>
                <td className="mono">{fmtDateTime(b.bookingTime)}</td>
                <td className="mono muted">{b.bookingStatus === 'CONFIRMED' ? fmtDateTime(b.expiresAt) : '—'}</td>
                <td><StatusBadge value={b.bookingStatus} /></td>
                <td className="gap-8">
                  {b.bookingStatus === 'CONFIRMED' && (
                    <>
                      <button className="btn btn-ghost btn-sm" onClick={() => showQr(b.bookingId)}>QR ticket</button>
                      <button className="btn btn-ghost btn-sm" onClick={() => handleExtend(b.bookingId)}>+30 min</button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleCancel(b.bookingId)}>Cancel</button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
