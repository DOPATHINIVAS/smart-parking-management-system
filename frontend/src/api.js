const BASE_URL = 'http://localhost:8080/api'

let onUnauthorized = null
export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn
}

export function getToken() {
  return localStorage.getItem('spms_token')
}
export function getSession() {
  const raw = localStorage.getItem('spms_session')
  return raw ? JSON.parse(raw) : null
}
export function setSession(session) {
  localStorage.setItem('spms_token', session.token)
  localStorage.setItem('spms_session', JSON.stringify(session))
}
export function clearSession() {
  localStorage.removeItem('spms_token')
  localStorage.removeItem('spms_session')
}

async function request(path, options = {}) {
  const token = getToken()
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  if (token) headers.Authorization = `Bearer ${token}`

  const res = await fetch(`${BASE_URL}${path}`, { ...options, headers })

  if (res.status === 401) {
    clearSession()
    if (onUnauthorized) onUnauthorized()
    throw new Error('Session expired — please log in again')
  }

  let body
  try {
    body = await res.json()
  } catch {
    body = null
  }
  if (!res.ok || (body && body.success === false)) {
    const message = body?.message || `Request failed (${res.status})`
    throw new Error(message)
  }
  return body?.data
}

const get = (path) => request(path)
const post = (path, data) => request(path, { method: 'POST', body: JSON.stringify(data) })
const put = (path, data) => request(path, { method: 'PUT', body: JSON.stringify(data) })
const del = (path) => request(path, { method: 'DELETE' })

// Fetches a binary (PDF/PNG) endpoint and returns an object URL for it.
async function getBlobUrl(path) {
  const token = getToken()
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  const res = await fetch(`${BASE_URL}${path}`, { headers })
  if (!res.ok) throw new Error(`Request failed (${res.status})`)
  const blob = await res.blob()
  return URL.createObjectURL(blob)
}

export const api = {
  // Auth
  signup: (dto) => post('/auth/signup', dto),
  login: (dto) => post('/auth/login', dto),

  // Vehicles
  getVehicles: (owner) => get(`/vehicles${owner ? `?owner=${encodeURIComponent(owner)}` : ''}`),
  getVehicle: (id) => get(`/vehicles/${id}`),
  searchVehicles: (query) => get(`/vehicles/search${query ? `?query=${encodeURIComponent(query)}` : ''}`),
  registerVehicle: (dto) => post('/vehicles', dto),
  updateVehicle: (id, dto) => put(`/vehicles/${id}`, dto),
  deleteVehicle: (id) => del(`/vehicles/${id}`),

  // Slots
  getSlots: () => get('/slots'),
  getAvailableSlots: () => get('/slots/available'),
  createSlot: (dto) => post('/slots', dto),
  updateSlot: (id, dto) => put(`/slots/${id}`, dto),
  deleteSlot: (id) => del(`/slots/${id}`),

  // Parking (check-in / check-out / history)
  checkIn: (dto) => post('/parking/checkin', dto),
  checkOut: (dto) => post('/parking/checkout', dto),
  getParkingHistory: () => get('/parking/history'),
  getVehicleHistory: (vehicleId) => get(`/parking/history/vehicle/${vehicleId}`),
  getReceiptUrl: (recordId) => getBlobUrl(`/parking/receipt/${recordId}`),

  // Bookings
  getBookings: () => get('/bookings'),
  getBooking: (id) => get(`/bookings/${id}`),
  createBooking: (dto) => post('/bookings', dto),
  updateBooking: (id, dto) => put(`/bookings/${id}`, dto),
  extendBooking: (id, minutes) => put(`/bookings/${id}/extend?minutes=${minutes}`),
  cancelBooking: (id) => del(`/bookings/${id}`),
  getBookingQrUrl: (id) => getBlobUrl(`/bookings/${id}/qrcode`),
  scanBookingCode: (code) => get(`/bookings/scan/${encodeURIComponent(code)}`),

  // Payments
  getPayments: () => get('/payments'),
  processPayment: (dto) => post('/payments', dto),

  // Dynamic pricing (ADMIN manages, everyone can read)
  getRates: () => get('/rates'),
  getRateForCategory: (category) => get(`/rates/${encodeURIComponent(category)}`),
  createRate: (dto) => post('/rates', dto),
  updateRate: (id, dto) => put(`/rates/${id}`, dto),
  deleteRate: (id) => del(`/rates/${id}`),

  // Dashboard (ADMIN)
  getDashboardStats: () => get('/dashboard/stats'),

  // Reports
  getOccupancyReport: (date) => get(`/reports/occupancy${date ? `?date=${date}` : ''}`),
  getRevenueReport: (startDate, endDate) =>
    get(`/reports/revenue?startDate=${startDate}&endDate=${endDate}`),
}
