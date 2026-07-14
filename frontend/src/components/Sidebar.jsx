const NAV = [
  { id: 'dashboard', label: 'Dashboard', tag: 'GATE', adminOnly: true },
  { id: 'checkinout', label: 'Check In / Out', tag: 'OPS', adminOnly: true },
  { id: 'vehicles', label: 'Vehicles', tag: 'REG' },
  { id: 'slots', label: 'Slots', tag: 'LOT', adminOnly: true },
  { id: 'bookings', label: 'Bookings', tag: 'RES' },
  { id: 'payments', label: 'Payments', tag: 'PAY' },
]

export default function Sidebar({ page, setPage, session, onLogout, isAdmin }) {
  const items = NAV.filter((item) => isAdmin || !item.adminOnly)

  return (
    <nav className="sidebar">
      <div className="sidebar-brand">
        <div className="sidebar-brand-mark">SPM<span>S</span></div>
        <div className="sidebar-brand-sub">
          {isAdmin ? 'Gate Control Console' : 'My Vehicles Portal'}
        </div>
      </div>
      <ul className="nav-list">
        {items.map((item) => (
          <li key={item.id} className={`nav-item ${page === item.id ? 'active' : ''}`}>
            <button onClick={() => setPage(item.id)}>
              {item.label}
              <span className="nav-tag">{item.tag}</span>
            </button>
          </li>
        ))}
      </ul>

      {session && (
        <div className="user-badge">
          <div className="user-badge-name">{session.fullName}</div>
          <div className="user-badge-role">{session.role === 'ADMIN' ? 'Parking Staff' : 'Vehicle Owner'}</div>
          <button onClick={onLogout}>Log out</button>
        </div>
      )}

      <div className="sidebar-foot">
        localhost:8080/api<br />
        status: connected
      </div>
    </nav>
  )
}
