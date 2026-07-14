import { useEffect, useState } from 'react'
import Sidebar from './components/Sidebar'
import Dashboard from './components/Dashboard'
import Vehicles from './components/Vehicles'
import Slots from './components/Slots'
import CheckInOut from './components/CheckInOut'
import Bookings from './components/Bookings'
import Payments from './components/Payments'
import Login from './components/Login'
import Signup from './components/Signup'
import ParkingBackdrop from './components/ParkingBackdrop'
import { getSession, clearSession, setUnauthorizedHandler } from './api'

const PAGES = {
  dashboard: Dashboard,
  vehicles: Vehicles,
  slots: Slots,
  checkinout: CheckInOut,
  bookings: Bookings,
  payments: Payments,
}

// USER (vehicle owner) only gets these — staff-only tools are hidden entirely
const USER_PAGES = ['vehicles', 'bookings', 'payments']

export default function App() {
  const [session, setSessionState] = useState(() => getSession())
  const [authScreen, setAuthScreen] = useState('login')
  const isAdmin = session?.role === 'ADMIN'
  const defaultPage = isAdmin ? 'dashboard' : 'vehicles'
  const [page, setPage] = useState(defaultPage)

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setSessionState(null)
    })
  }, [])

  function handleAuthed(newSession) {
    setSessionState(newSession)
    setPage(newSession.role === 'ADMIN' ? 'dashboard' : 'vehicles')
  }

  function handleLogout() {
    clearSession()
    setSessionState(null)
    setAuthScreen('login')
  }

  if (!session) {
    return authScreen === 'login'
      ? <Login onAuthed={handleAuthed} goToSignup={() => setAuthScreen('signup')} />
      : <Signup onAuthed={handleAuthed} goToLogin={() => setAuthScreen('login')} />
  }

  const allowedPage = isAdmin || USER_PAGES.includes(page) ? page : defaultPage
  const Page = PAGES[allowedPage] || Dashboard

  return (
    <>
      <ParkingBackdrop variant="app" />
      <div className="app-shell">
        <Sidebar page={allowedPage} setPage={setPage} session={session} onLogout={handleLogout} isAdmin={isAdmin} />
        <main className="main">
          <Page isAdmin={isAdmin} session={session} />
        </main>
      </div>
    </>
  )
}
