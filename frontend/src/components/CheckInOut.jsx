import { useEffect, useState } from 'react'
import { api } from '../api'
import { Banner, Plate, fmtDateTime, fmtMoney } from './Shared'

export default function CheckInOut() {
  const [available, setAvailable] = useState([])
  const [active, setActive] = useState([])
  const [error, setError] = useState('')
  const [ok, setOk] = useState('')

  const [inNumber, setInNumber] = useState('')
  const [inSlot, setInSlot] = useState('')
  const [inBusy, setInBusy] = useState(false)

  const [outNumber, setOutNumber] = useState('')
  const [outMethod, setOutMethod] = useState('Cash')
  const [outBusy, setOutBusy] = useState(false)
  const [lastReceipt, setLastReceipt] = useState(null)

  async function load() {
    setError('')
    try {
      const [slots, history] = await Promise.all([api.getAvailableSlots(), api.getParkingHistory()])
      setAvailable(slots)
      setActive(history.filter((r) => r.isActive))
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [])

  async function handleCheckIn(e) {
    e.preventDefault()
    setError(''); setOk(''); setInBusy(true)
    try {
      const record = await api.checkIn({
        vehicleNumber: inNumber.trim().toUpperCase(),
        slotId: inSlot ? Number(inSlot) : null,
      })
      setOk(`${record.vehicleNumber} checked in to slot ${record.slotNumber}`)
      setInNumber(''); setInSlot('')
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setInBusy(false)
    }
  }

  async function handleCheckOut(e) {
    e.preventDefault()
    setError(''); setOk(''); setOutBusy(true); setLastReceipt(null)
    try {
      const record = await api.checkOut({
        vehicleNumber: outNumber.trim().toUpperCase(),
        paymentMethod: outMethod,
      })
      setOk(`${record.vehicleNumber} checked out — fee ${fmtMoney(record.parkingFee)}`)
      setLastReceipt(record)
      setOutNumber('')
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setOutBusy(false)
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Check In / Out</h1>
          <div className="page-sub">Gate operations</div>
        </div>
      </div>

      <Banner type="error" message={error} onClose={() => setError('')} />
      <Banner type="ok" message={ok} onClose={() => setOk('')} />

      <div className="grid-2">
        <div className="panel">
          <div className="section-title">Check in <span className="count">{available.length} open</span></div>
          <form onSubmit={handleCheckIn}>
            <div className="field" style={{ marginBottom: 12 }}>
              <label>Vehicle number</label>
              <input required placeholder="KA01AB1234" value={inNumber}
                onChange={(e) => setInNumber(e.target.value.toUpperCase())} />
            </div>
            <div className="field" style={{ marginBottom: 14 }}>
              <label>Slot (optional — auto-assigned if left blank)</label>
              <select value={inSlot} onChange={(e) => setInSlot(e.target.value)}>
                <option value="">Auto-assign next available</option>
                {available.map((s) => (
                  <option key={s.slotId} value={s.slotId}>{s.slotNumber} · {s.slotType}</option>
                ))}
              </select>
            </div>
            <button className="btn btn-primary" disabled={inBusy}>
              {inBusy ? 'Checking in…' : 'Check in vehicle'}
            </button>
          </form>
          <p className="muted mono" style={{ fontSize: 11, marginTop: 12 }}>
            Vehicle must already be registered under Vehicles.
          </p>
        </div>

        <div className="panel">
          <div className="section-title">Check out</div>
          <form onSubmit={handleCheckOut}>
            <div className="field" style={{ marginBottom: 12 }}>
              <label>Vehicle number</label>
              <input required placeholder="KA01AB1234" value={outNumber}
                onChange={(e) => setOutNumber(e.target.value.toUpperCase())} />
            </div>
            <div className="field" style={{ marginBottom: 14 }}>
              <label>Payment method</label>
              <select value={outMethod} onChange={(e) => setOutMethod(e.target.value)}>
                <option>Cash</option>
                <option>Card</option>
                <option>UPI</option>
                <option>Online</option>
              </select>
            </div>
            <button className="btn btn-dark" disabled={outBusy}>
              {outBusy ? 'Processing…' : 'Check out & bill'}
            </button>
          </form>

          {lastReceipt && (
            <div className="mono" style={{ marginTop: 16, fontSize: 12.5, background: 'var(--concrete)', borderRadius: 8, padding: 12 }}>
              <div><strong>{lastReceipt.vehicleNumber}</strong> · slot {lastReceipt.slotNumber}</div>
              <div>in: {fmtDateTime(lastReceipt.entryTime)}</div>
              <div>out: {fmtDateTime(lastReceipt.exitTime)}</div>
              <div>fee: {fmtMoney(lastReceipt.parkingFee)}</div>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                style={{ marginTop: 10 }}
                onClick={async () => {
                  try {
                    const url = await api.getReceiptUrl(lastReceipt.recordId)
                    window.open(url, '_blank')
                  } catch (e) {
                    setError(e.message)
                  }
                }}
              >
                Download PDF receipt
              </button>
            </div>
          )}
        </div>
      </div>

      <div className="panel">
        <div className="section-title">
          Currently parked <span className="count">{active.length}</span>
        </div>
        <table className="data">
          <thead>
            <tr>
              <th>Vehicle</th>
              <th>Owner</th>
              <th>Slot</th>
              <th>Entry time</th>
            </tr>
          </thead>
          <tbody>
            {active.length === 0 && (
              <tr className="empty-row"><td colSpan={4}>No vehicles currently parked.</td></tr>
            )}
            {active.map((r) => (
              <tr key={r.recordId}>
                <td><Plate number={r.vehicleNumber} /></td>
                <td>{r.ownerName}</td>
                <td className="mono">{r.slotNumber}</td>
                <td className="mono">{fmtDateTime(r.entryTime)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
