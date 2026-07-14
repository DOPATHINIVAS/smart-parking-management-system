// Ambient animated parking-lot illustration used as a page backdrop.
// Built as SVG + CSS (not a photo/video) so it ships with zero external
// assets and never breaks on a bad hotlink, while still giving the
// "vehicles coming and going" feel that was asked for.

const BAY_COUNT = 14

// A varied, vivid palette (deliberately not limited to the core UI theme
// colors — these are illustration accents, not interface chrome).
const PALETTE = {
  red: '#e0523f',
  blue: '#3f7fc4',
  teal: '#3fb8b0',
  green: '#4caf72',
  purple: '#9a67c9',
  orange: '#e69138',
  yellow: '#e8c23a',
  white: '#eceae3',
  charcoal: '#4c4f55',
  maroon: '#a34a4a',
}

function BayLines({ y, height }) {
  const width = 1200
  const spacing = width / BAY_COUNT
  const lines = []
  for (let i = 1; i < BAY_COUNT; i++) {
    const x = i * spacing
    lines.push(
      <line key={i} x1={x} y1={y} x2={x} y2={y + height}
        stroke="var(--marking-yellow)" strokeWidth="4" strokeOpacity="0.35" />
    )
  }
  return <>{lines}</>
}

// ---- Vehicle silhouettes ----

function Sedan({ color }) {
  return (
    <>
      <rect x="-34" y="-15" width="68" height="30" rx="9" fill={color} />
      <rect x="-18" y="-11" width="38" height="13" rx="4" fill="var(--asphalt)" opacity="0.35" />
      <circle cx="-19" cy="15" r="6" fill="var(--asphalt)" opacity="0.55" />
      <circle cx="19" cy="15" r="6" fill="var(--asphalt)" opacity="0.55" />
    </>
  )
}

function SUV({ color }) {
  return (
    <>
      <rect x="-38" y="-19" width="76" height="38" rx="10" fill={color} />
      <rect x="-24" y="-15" width="30" height="15" rx="4" fill="var(--asphalt)" opacity="0.35" />
      <rect x="10" y="-15" width="18" height="15" rx="4" fill="var(--asphalt)" opacity="0.35" />
      <circle cx="-22" cy="19" r="7" fill="var(--asphalt)" opacity="0.55" />
      <circle cx="22" cy="19" r="7" fill="var(--asphalt)" opacity="0.55" />
    </>
  )
}

function Truck({ color }) {
  return (
    <>
      <rect x="-42" y="-16" width="30" height="32" rx="5" fill={color} />
      <rect x="-14" y="-20" width="56" height="40" rx="4" fill={color} opacity="0.82" />
      <rect x="-36" y="-11" width="16" height="12" rx="3" fill="var(--asphalt)" opacity="0.35" />
      <circle cx="-30" cy="18" r="7" fill="var(--asphalt)" opacity="0.55" />
      <circle cx="24" cy="18" r="7" fill="var(--asphalt)" opacity="0.55" />
    </>
  )
}

function Bike({ color }) {
  return (
    <>
      <rect x="-20" y="-6" width="40" height="10" rx="5" fill={color} />
      <circle cx="-14" cy="9" r="9" fill="none" stroke={color} strokeWidth="3.5" />
      <circle cx="14" cy="9" r="9" fill="none" stroke={color} strokeWidth="3.5" />
      <rect x="-4" y="-16" width="8" height="12" rx="2" fill={color} opacity="0.85" />
    </>
  )
}

const SHAPES = { sedan: Sedan, suv: SUV, truck: Truck, bike: Bike }

function ParkedVehicle({ x, y, color, type = 'sedan', flip }) {
  const Shape = SHAPES[type]
  return (
    <g transform={`translate(${x}, ${y}) ${flip ? 'scale(1,-1)' : ''}`} opacity="0.6">
      <Shape color={color} />
    </g>
  )
}

// Straight through-traffic in the middle lane. Vertical position is on a
// static outer group so the CSS `transform` animation (translateX only)
// never clobbers it — CSS transform replaces the whole property rather
// than composing with the SVG transform attribute.
function LaneVehicle({ className, y, color, type }) {
  const Shape = SHAPES[type]
  return (
    <g transform={`translate(0, ${y})`}>
      <g className={className}>
        <Shape color={color} />
      </g>
    </g>
  )
}

// A vehicle that drives in from the edge and settles into an empty bay
// (or the reverse: pulls out of a bay and drives off). The whole path —
// including the vertical component — lives in the keyframes, so it's a
// single animated group with no separate static transform to conflict with.
function PathVehicle({ className, color, type }) {
  const Shape = SHAPES[type]
  return (
    <g className={className}>
      <Shape color={color} />
    </g>
  )
}

export default function ParkingBackdrop({ variant = 'app' }) {
  const strong = variant === 'auth'
  return (
    <div className={`parking-backdrop ${strong ? 'parking-backdrop-auth' : 'parking-backdrop-app'}`} aria-hidden="true">
      <svg viewBox="0 0 1200 800" preserveAspectRatio="xMidYMid slice">
        <defs>
          <linearGradient id="pb-asphalt" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="var(--asphalt-2)" />
            <stop offset="100%" stopColor="var(--asphalt)" />
          </linearGradient>
        </defs>
        <rect width="1200" height="800" fill="url(#pb-asphalt)" />

        {/* upper bay row — a couple of bays left open as targets for incoming vehicles */}
        <BayLines y={40} height={150} />
        <ParkedVehicle x={128} y={115} color={PALETTE.orange} type="suv" />
        <ParkedVehicle x={300} y={115} color={PALETTE.charcoal} type="sedan" />
        <ParkedVehicle x={990} y={115} color={PALETTE.green} type="sedan" />
        <ParkedVehicle x={1130} y={115} color={PALETTE.yellow} type="bike" />

        {/* middle lane: steady through-traffic in both directions */}
        <LaneVehicle className="pb-drive pb-drive-1" y={330} color={PALETTE.red} type="sedan" />
        <LaneVehicle className="pb-drive pb-drive-2" y={470} color={PALETTE.white} type="truck" />

        {/* vehicles actively arriving / leaving */}
        <PathVehicle className="pb-enter pb-enter-1" color={PALETTE.blue} type="suv" />
        <PathVehicle className="pb-enter pb-enter-2" color={PALETTE.purple} type="bike" />
        <PathVehicle className="pb-leave pb-leave-1" color={PALETTE.teal} type="sedan" />
        <PathVehicle className="pb-leave pb-leave-2" color={PALETTE.maroon} type="suv" />

        {/* lower bay row (flipped so cars "face" the lane) */}
        <BayLines y={600} height={150} />
        <ParkedVehicle x={130} y={680} color={PALETTE.charcoal} type="truck" flip />
        <ParkedVehicle x={470} y={680} color={PALETTE.white} type="sedan" flip />
        <ParkedVehicle x={1130} y={680} color={PALETTE.orange} type="bike" flip />
      </svg>
    </div>
  )
}
