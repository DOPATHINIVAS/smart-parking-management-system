import { useEffect, useMemo, useState, Fragment } from 'react'
import { api } from '../api'
import { Banner, Plate, fmtDateTime, fmtMoney } from './Shared'

function MethodChip({ method }) {
  const cls = (method || '').toLowerCase()
  return <span className={`method-chip ${cls}`}>{method || 'Unknown'}</span>
}

export default function Payments({ isAdmin }) {
  const [payments, setPayments] = useState([])
  const [records, setRecords] = useState([])
  const [recordId, setRecordId] = useState('')
  const [amount, setAmount] = useState('')
  const [method, setMethod] = useState('Cash')
  const [error, setError] = useState('')
  const [ok, setOk] = useState('')
  const [busy, setBusy] = useState(false)
  const [expanded, setExpanded] = useState(null)

  async function load() {
    setError('')
    try {
      if (isAdmin) {
        const [p, history] = await Promise.all([api.getPayments(), api.getParkingHistory()])
        setPayments(p)
        setRecords(history.filter((r) => !r.isActive))
      } else {
        setPayments(await api.getPayments())
      }
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [isAdmin])

  async function handleProcess(e) {
    e.preventDefault()
    setError(''); setOk(''); setBusy(true)
    try {
      const p = await api.processPayment({
        recordId: Number(recordId),
        amount: Number(amount),
        paymentMethod: method,
      })
      setOk(`Payment #${p.paymentId} of ${fmtMoney(p.amount)} recorded`)
      setRecordId(''); setAmount('')
      load()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  const total = payments.reduce((sum, p) => sum + (p.amount || 0), 0)
  const byMethod = useMemo(() => {
    const map = {}
    for (const p of payments) {
      const key = p.paymentMethod || 'Unknown'
      map[key] = (map[key] || 0) + (p.amount || 0)
    }
    return map
  }, [payments])

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Payments</h1>
          <div className="page-sub">
            {isAdmin
              ? 'Checkout billing is automatic — this covers manual entries'
              : 'Payment history for your vehicles'}
          </div>
        </div>
      </div>

      <Banner type="error" message={error} onClose={() => setError('')} />
      <Banner type="ok" message={ok} onClose={() => setOk('')} />

      <div className="pay-summary">
        <div className="stat-tile">
          <div className="stat-value">{fmtMoney(total)}</div>
          <div className="stat-label">Total {isAdmin ? 'collected' : 'paid'}</div>
        </div>
        {Object.entries(byMethod).map(([m, amt]) => (
          <div className="stat-tile" key={m}>
            <div className="stat-value">{fmtMoney(amt)}</div>
            <div className="stat-label">via {m}</div>
          </div>
        ))}
      </div>

      {isAdmin && (
        <div className="panel">
          <div className="section-title">Process a manual payment</div>
          <form onSubmit={handleProcess}>
            <div className="form-row">
              <div className="field">
                <label>Parking record</label>
                <select required value={recordId} onChange={(e) => setRecordId(e.target.value)}>
                  <option value="">Select completed record…</option>
                  {records.map((r) => (
                    <option key={r.recordId} value={r.recordId}>
                      #{r.recordId} · {r.vehicleNumber} · {fmtMoney(r.parkingFee)}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label>Amount (₹)</label>
                <input required type="number" min="0" step="0.01" value={amount}
                  onChange={(e) => setAmount(e.target.value)} placeholder="0.00" />
              </div>
              <div className="field">
                <label>Method</label>
                <select value={method} onChange={(e) => setMethod(e.target.value)}>
                  <option>Cash</option>
                  <option>Card</option>
                  <option>UPI</option>
                  <option>Online</option>
                </select>
              </div>
            </div>
            <button className="btn btn-primary" disabled={busy}>{busy ? 'Processing…' : 'Record payment'}</button>
          </form>
        </div>
      )}

      <div className="panel">
        <div className="section-title">
          Payment log <span className="count">{payments.length}</span>
          <span className="muted mono" style={{ fontSize: 11, fontWeight: 400, marginLeft: 'auto' }}>
            click a row for full details
          </span>
        </div>
        <table className="data">
          <thead>
            <tr>
              <th>#</th>
              <th>Vehicle</th>
              <th>Amount</th>
              <th>Method</th>
              <th>Date</th>
            </tr>
          </thead>
          <tbody>
            {payments.length === 0 && (
              <tr className="empty-row"><td colSpan={5}>No payments recorded yet.</td></tr>
            )}
            {[...payments].reverse().map((p) => (
              <Fragment key={p.paymentId}>
                <tr className="pay-row"
                  onClick={() => setExpanded(expanded === p.paymentId ? null : p.paymentId)}>
                  <td className="mono muted">#{p.paymentId}</td>
                  <td><Plate number={p.vehicleNumber} /></td>
                  <td className="mono">{fmtMoney(p.amount)}</td>
                  <td><MethodChip method={p.paymentMethod} /></td>
                  <td className="mono">{fmtDateTime(p.paymentDate)}</td>
                </tr>
                {expanded === p.paymentId && (
                  <tr>
                    <td colSpan={5} style={{ padding: 0, border: 'none' }}>
                      <div className="pay-detail">
                        <div className="pay-detail-grid">
                          <div className="pay-detail-item">
                            <div className="k">Payment ID</div>
                            <div className="v">#{p.paymentId}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Parking record</div>
                            <div className="v">#{p.recordId}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Vehicle</div>
                            <div className="v">{p.vehicleNumber}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Owner</div>
                            <div className="v">{p.ownerName || '—'}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Slot</div>
                            <div className="v">{p.slotNumber || '—'}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Amount</div>
                            <div className="v">{fmtMoney(p.amount)}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Method</div>
                            <div className="v"><MethodChip method={p.paymentMethod} /></div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Entry time</div>
                            <div className="v">{fmtDateTime(p.entryTime)}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Exit time</div>
                            <div className="v">{fmtDateTime(p.exitTime)}</div>
                          </div>
                          <div className="pay-detail-item">
                            <div className="k">Paid on</div>
                            <div className="v">{fmtDateTime(p.paymentDate)}</div>
                          </div>
                        </div>
                      </div>
                    </td>
                  </tr>
                )}
              </Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
