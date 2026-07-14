import { useEffect, useMemo, useState } from 'react'
import { api } from '../api'
import { Banner, Plate, fmtDateTime } from './Shared'

const EMPTY = { slotNumber: '', slotType: 'Standard', floorNumber: 1, category: 'CAR' }
const CATEGORIES = ['BIKE', 'CAR', 'SUV', 'EV', 'HANDICAPPED', 'VIP', 'STAFF', 'VISITOR']
const STATUSES = ['AVAILABLE', 'RESERVED', 'MAINTENANCE', 'BLOCKED']

export default function Slots({ isAdmin }) {
  const [slots, setSlots] = useState([])
  const [activeRecords, setActiveRecords] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [floor, setFloor] = useState('ALL')
  const [selected, setSelected] = useState(null)

  async function load() {
    setError('')
    try {
      const [allSlots, history] = await Promise.all([api.getSlots(), api.getParkingHistory()])
      setSlots(allSlots)
      setActiveRecords(history.filter((r) => r.isActive))
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [])

  async function handleCreate(e) {
    e.preventDefault()
    setError(''); setBusy(true)
    try {
      await api.createSlot(form)
      setForm(EMPTY)
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  async function handleDelete(id, number) {
    if (!confirm(`Delete slot ${number}?`)) return
    setError('')
    try {
      await api.deleteSlot(id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  async function handleStatusChange(slot, status) {
    setError('')
    try {
      await api.updateSlot(slot.slotId, { ...slot, status })
      setSelected(null)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const floors = useMemo(() => {
    const set = new Set(slots.map((s) => s.floorNumber || 1))
    return Array.from(set).sort((a, b) => a - b)
  }, [slots])

  const visibleSlots = floor === 'ALL' ? slots : slots.filter((s) => (s.floorNumber || 1) === floor)

  const counts = slots.reduce((acc, s) => {
    const k = (s.status || 'UNKNOWN').toLowerCase()
    acc[k] = (acc[k] || 0) + 1
    return acc
  }, {})

  const selectedRecord = selected
    ? activeRecords.find((r) => r.slotNumber === selected.slotNumber)
    : null

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Slots</h1>
          <div className="page-sub">Live indicator board — lot layout</div>
        </div>
        <div className="gap-8 mono" style={{ fontSize: 12 }}>
          <span style={{ color: 'var(--signal-green)' }}>● {counts.available || 0} open</span>
          <span style={{ color: 'var(--signal-red)' }}>● {counts.occupied || 0} occupied</span>
          <span style={{ color: 'var(--signal-amber)' }}>● {counts.reserved || 0} reserved</span>
          <span style={{ color: '#8a8f98' }}>● {(counts.maintenance || 0) + (counts.blocked || 0)} unavailable</span>
        </div>
      </div>

      <Banner message={error} onClose={() => setError('')} />

      {isAdmin && (
        <div className="panel">
          <div className="section-title">Add a slot</div>
          <form onSubmit={handleCreate}>
            <div className="form-row">
              <div className="field">
                <label>Slot number</label>
                <input required placeholder="A-01" value={form.slotNumber}
                  onChange={(e) => setForm({ ...form, slotNumber: e.target.value.toUpperCase() })} />
              </div>
              <div className="field">
                <label>Slot type</label>
                <select value={form.slotType} onChange={(e) => setForm({ ...form, slotType: e.target.value })}>
                  <option>Standard</option>
                  <option>Compact</option>
                  <option>Handicapped</option>
                </select>
              </div>
              <div className="field">
                <label>Floor</label>
                <input type="number" min="1" value={form.floorNumber}
                  onChange={(e) => setForm({ ...form, floorNumber: Number(e.target.value) || 1 })} />
              </div>
              <div className="field">
                <label>Category</label>
                <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                  {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
                </select>
              </div>
            </div>
            <button className="btn btn-primary" disabled={busy}>{busy ? 'Adding…' : 'Add slot'}</button>
          </form>
        </div>
      )}

      <div className="panel">
        <div className="section-title">
          Lot layout <span className="count">{visibleSlots.length}</span>
        </div>

        {floors.length > 1 && (
          <div className="gap-8" style={{ marginBottom: 14 }}>
            <button className={`btn btn-sm ${floor === 'ALL' ? 'btn-primary' : 'btn-ghost'}`} onClick={() => setFloor('ALL')}>All floors</button>
            {floors.map((f) => (
              <button key={f} className={`btn btn-sm ${floor === f ? 'btn-primary' : 'btn-ghost'}`} onClick={() => setFloor(f)}>
                Floor {f}
              </button>
            ))}
          </div>
        )}

        {visibleSlots.length === 0 ? (
          <div className="muted mono" style={{ padding: '20px 0', textAlign: 'center', fontSize: 12.5 }}>
            No slots yet{isAdmin ? ' — add the first one above.' : ' on this floor.'}
          </div>
        ) : (
          <div className="slot-grid">
            {visibleSlots.map((s) => (
              <div key={s.slotId} className={`slot-tile ${(s.status || '').toLowerCase()}`}
                onClick={() => setSelected(s)}>
                <div className="lamp" />
                <div className="slot-num">{s.slotNumber}</div>
                <div className="slot-type">{s.category || s.slotType || 'standard'} · F{s.floorNumber || 1}</div>
                {isAdmin && (
                  <button onClick={(e) => { e.stopPropagation(); handleDelete(s.slotId, s.slotNumber) }}>remove</button>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      {selected && (
        <div className="modal-backdrop" onClick={() => setSelected(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="section-title">Slot {selected.slotNumber}</div>
            <div className="modal-row"><span>Status</span><b>{selected.status}</b></div>
            <div className="modal-row"><span>Floor</span><b>{selected.floorNumber || 1}</b></div>
            <div className="modal-row"><span>Category</span><b>{selected.category || '—'}</b></div>
            <div className="modal-row"><span>Type</span><b>{selected.slotType || '—'}</b></div>

            {selectedRecord ? (
              <>
                <div className="modal-row"><span>Vehicle</span><b><Plate number={selectedRecord.vehicleNumber} /></b></div>
                <div className="modal-row"><span>Owner</span><b>{selectedRecord.ownerName || '—'}</b></div>
                <div className="modal-row"><span>Entry time</span><b>{fmtDateTime(selectedRecord.entryTime)}</b></div>
              </>
            ) : (
              <div className="muted" style={{ marginTop: 8, fontSize: 12.5 }}>No vehicle currently parked here.</div>
            )}

            {isAdmin && (
              <div style={{ marginTop: 14 }}>
                <div className="section-title" style={{ fontSize: 11 }}>Change status</div>
                <div className="gap-8">
                  {STATUSES.map((st) => (
                    <button key={st} className="btn btn-ghost btn-sm" disabled={selected.status === st}
                      onClick={() => handleStatusChange(selected, st)}>
                      {st}
                    </button>
                  ))}
                </div>
              </div>
            )}

            <button className="btn btn-ghost" style={{ marginTop: 14 }} onClick={() => setSelected(null)}>Close</button>
          </div>
        </div>
      )}
    </>
  )
}
