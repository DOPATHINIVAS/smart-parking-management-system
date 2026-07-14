export function Plate({ number }) {
  return <span className="plate">{number || '—'}</span>
}

export function StatusBadge({ value }) {
  const v = (value || '').toLowerCase()
  return (
    <span className={`status ${v}`}>
      <span className="status-dot" />
      {value || 'UNKNOWN'}
    </span>
  )
}

export function Banner({ type = 'error', message, onClose }) {
  if (!message) return null
  return (
    <div className={`banner ${type}`} onClick={onClose} title="Click to dismiss">
      {type === 'error' ? '⚠ ' : '✓ '}
      {message}
    </div>
  )
}

export function fmtDateTime(value) {
  if (!value) return '—'
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return value
  return d.toLocaleString(undefined, {
    month: 'short', day: '2-digit', hour: '2-digit', minute: '2-digit',
  })
}

export function fmtMoney(value) {
  if (value === null || value === undefined) return '—'
  return `₹${Number(value).toFixed(2)}`
}
