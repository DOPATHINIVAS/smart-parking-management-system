import { useEffect, useState } from 'react'
import {
  ResponsiveContainer, LineChart, Line, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend,
} from 'recharts'
import { api } from '../api'
import { Banner, fmtMoney } from './Shared'

const PIE_COLORS = ['#3fb950', '#f85149', '#d29922', '#8a8f98', '#58a6ff', '#bc8cff']

function todayISO() {
  return new Date().toISOString().slice(0, 10)
}

export default function Dashboard() {
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')

  async function load() {
    setError('')
    try {
      setStats(await api.getDashboardStats())
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => {
    load()
    const t = setInterval(load, 30000) // auto-refresh every 30s
    return () => clearInterval(t)
  }, [])

  const cards = stats ? [
    { label: 'Total slots', value: stats.totalSlots },
    { label: 'Available', value: stats.availableSlots, color: 'var(--signal-green)' },
    { label: 'Occupied', value: stats.occupiedSlots, color: 'var(--signal-red)' },
    { label: 'Reserved', value: stats.reservedSlots, color: 'var(--signal-amber)' },
    { label: 'Vehicles parked now', value: stats.vehiclesParked },
    { label: "Today's check-ins", value: stats.todayCheckIns },
    { label: "Today's check-outs", value: stats.todayCheckOuts },
    { label: "Today's revenue", value: fmtMoney(stats.todayRevenue) },
    { label: 'Revenue (MTD)', value: fmtMoney(stats.monthlyRevenue) },
    { label: 'Active bookings', value: stats.activeBookings },
    { label: 'Registered users', value: stats.registeredUsers },
    { label: 'Registered vehicles', value: stats.registeredVehicles },
  ] : []

  return (
    <>
      <div className="page-head">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <div className="page-sub">Today · {todayISO()}</div>
        </div>
        <button className="btn btn-ghost btn-sm" onClick={load}>Refresh</button>
      </div>

      <Banner message={error} onClose={() => setError('')} />

      <div className="grid-stats">
        {cards.map((c) => (
          <div className="stat-tile" key={c.label}>
            <div className="stat-value" style={c.color ? { color: c.color } : undefined}>{c.value ?? '—'}</div>
            <div className="stat-label">{c.label}</div>
          </div>
        ))}
      </div>

      {stats && (
        <>
          <div className="form-row">
            <div className="panel" style={{ flex: 1, minWidth: 320 }}>
              <div className="section-title">Daily revenue (last 7 days)</div>
              <ResponsiveContainer width="100%" height={220}>
                <LineChart data={stats.dailyRevenue}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--asphalt-3)" />
                  <XAxis dataKey="label" tick={{ fontSize: 11 }} />
                  <YAxis tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="value" stroke="#58a6ff" strokeWidth={2} dot={false} />
                </LineChart>
              </ResponsiveContainer>
            </div>

            <div className="panel" style={{ flex: 1, minWidth: 320 }}>
              <div className="section-title">Booking trend (last 7 days)</div>
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={stats.bookingTrend}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--asphalt-3)" />
                  <XAxis dataKey="label" tick={{ fontSize: 11 }} />
                  <YAxis tick={{ fontSize: 11 }} allowDecimals={false} />
                  <Tooltip />
                  <Bar dataKey="value" fill="#bc8cff" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="form-row">
            <div className="panel" style={{ flex: 1, minWidth: 280 }}>
              <div className="section-title">Occupancy breakdown</div>
              <ResponsiveContainer width="100%" height={220}>
                <PieChart>
                  <Pie data={stats.occupancyBreakdown} dataKey="value" nameKey="label" outerRadius={80} label>
                    {stats.occupancyBreakdown.map((_, i) => (
                      <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>

            <div className="panel" style={{ flex: 1, minWidth: 280 }}>
              <div className="section-title">Vehicle type distribution</div>
              <ResponsiveContainer width="100%" height={220}>
                <PieChart>
                  <Pie data={stats.vehicleTypeDistribution} dataKey="value" nameKey="label" outerRadius={80} label>
                    {stats.vehicleTypeDistribution.map((_, i) => (
                      <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            </div>

            <div className="panel" style={{ flex: 2, minWidth: 320 }}>
              <div className="section-title">Peak parking hours</div>
              <ResponsiveContainer width="100%" height={220}>
                <BarChart data={stats.peakHours}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--asphalt-3)" />
                  <XAxis dataKey="label" tick={{ fontSize: 9 }} interval={2} />
                  <YAxis tick={{ fontSize: 11 }} allowDecimals={false} />
                  <Tooltip />
                  <Bar dataKey="value" fill="#3fb950" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </>
      )}
    </>
  )
}
