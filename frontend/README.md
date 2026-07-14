# SPMS Frontend — Gate Control Console

A React + Vite frontend for the Smart Parking Management System backend
(`com.spms` Spring Boot project, `/api/...` endpoints).

## Run it

```bash
npm install
npm run dev
```

Opens at `http://localhost:5173`. It talks to your Spring Boot backend at
`http://localhost:8080/api` (see `src/api.js` — change `BASE_URL` there if
your backend runs elsewhere).

**Make sure the backend is running first** (`http://localhost:8080`) —
every page here calls it directly. CORS is already open on all controllers
(`@CrossOrigin(origins = "*")`), so no extra backend config is needed.

## Pages

- **Dashboard** — today's occupancy + this month's revenue + recent activity,
  pulled from `/api/reports/occupancy` and `/api/reports/revenue`.
- **Check In / Out** — the main gate operation screen: check a registered
  vehicle in (auto-assigns a slot if you don't pick one), check it out and
  bill it, see who's currently parked.
- **Vehicles** — register vehicles, search by owner, remove records.
  A vehicle must be registered here before it can check in.
- **Slots** — add/remove parking slots, see the live lot layout as an
  indicator-light grid (green = available, red = occupied, amber = reserved).
- **Bookings** — reserve a slot for a vehicle in advance, cancel bookings.
- **Payments** — checkout billing is automatic, but you can also log a
  manual payment against a completed (checked-out) parking record here.

## Typical flow to test end-to-end

1. **Slots** → add a couple of slots (e.g. `A-01`, `A-02`).
2. **Vehicles** → register a vehicle (e.g. `KA01AB1234`).
3. **Check In / Out** → check that vehicle in.
4. **Check In / Out** → check it back out — a payment is created automatically.
5. **Dashboard** / **Payments** → see the activity and revenue reflected.

## Notes

- No routing library — page switching is plain state in `App.jsx`, since this
  is a single operator console, not a multi-URL site.
- No UI framework — plain CSS in `src/styles.css` with a small design-token
  set at the top (asphalt/marking-yellow/signal colors) matching the parking
  domain.
- Errors from the backend (`ApiResponse.error(...)`) surface directly in the
  red banner at the top of each page.
