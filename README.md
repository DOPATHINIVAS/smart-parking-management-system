# Smart Parking Management System (SPMS)

A full-featured Spring Boot REST API for managing parking operations, with a
React frontend in [`/frontend`](./frontend) (Gate Control Console).

**Backend stack:** Spring Boot 3.2 · Java 17 · Hibernate/JPA · MySQL · Maven · Spring Security (JWT)
**Frontend stack:** React 18 · Vite

## Authentication & roles

- **USER** (vehicle owner) — signs up from the app, sees and manages only their own vehicles, bookings, and payments.
- **ADMIN** (parking staff) — logs in with an account provisioned directly in the database, sees and manages everything (all vehicles, slots, check-in/out, reports, manual payments).

Login issues a JWT (24h expiry) that the frontend stores and sends as
`Authorization: Bearer <token>` on every request.

**There is no public admin signup** — `POST /api/auth/signup` always creates a `USER` account.
The simplest, always-correct way to create your first ADMIN account:

1. Sign up normally through the app (or `POST /api/auth/signup`) with the
   credentials you want the admin to use — this stores the password
   correctly BCrypt-hashed for you.
2. Promote that account to ADMIN directly in MySQL:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE username = 'yourusername';
   ```
3. Log out and log back in (or just log in again) so the app picks up the new role.

(Don't hand-write a BCrypt hash into an `INSERT` — get it wrong and the
password just won't work. Signing up through the app and promoting via
`UPDATE` guarantees a valid hash.)

## Running both together

1. Start the backend first (steps below) — it must be up on `http://localhost:8080`.
2. In a second terminal:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
3. Open `http://localhost:5173`. The frontend talks to the backend at
   `http://localhost:8080/api` (see `frontend/src/api.js` if you need to
   change that). CORS is already open on every controller
   (`@CrossOrigin(origins = "*")`), so no extra config is needed.

See [`frontend/README.md`](./frontend/README.md) for what each page does and
a suggested end-to-end test flow.

---

---

## Quick Start

### 1. Prerequisites
- Java 17+
- MySQL 8+
- Maven 3.8+

### 2. Database Setup
```sql
CREATE DATABASE spms_db;
```
Or just start the app — `createDatabaseIfNotExist=true` in the JDBC URL creates it for you.

### 3. Configure `application.properties`
```
spring.datasource.url=jdbc:mysql://localhost:3306/spms_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=<your_password>
```
This project ships already configured for `root` / `2555` on `localhost:3306`
(database `spms_db`) — update it if your local MySQL differs.
Tables are auto-created by Hibernate on first run (`ddl-auto=update`),
including the new `users` table and the `user_id` column on `vehicles`.

### 4. Run
```bash
mvn spring-boot:run
```
Server starts at: `http://localhost:8080`

### 5. Viewing the tables in MySQL
```bash
mysql -u root -p2555 spms_db
```
```sql
SHOW TABLES;
-- users, vehicles, parking_slots, parking_records, bookings, payments
SELECT * FROM users;
SELECT * FROM vehicles;
```
Or open the `spms_db` schema in MySQL Workbench with the same credentials.

---

## Project Structure
```
src/main/java/com/spms/
├── SmartParkingManagementSystemApplication.java
├── controller/          # REST Controllers
│   ├── VehicleController.java
│   ├── ParkingSlotController.java
│   ├── BookingController.java
│   ├── ParkingController.java
│   ├── PaymentController.java
│   └── ReportController.java
├── service/             # Service Interfaces
├── serviceimpl/         # Service Implementations (business logic)
├── repository/          # Spring Data JPA Repositories
├── entity/              # JPA Entities (DB tables)
├── dto/                 # Data Transfer Objects
└── exception/           # Custom Exceptions & Global Handler
```

---

## REST API Reference

### Auth APIs (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Create a USER (vehicle owner) account |
| POST | `/api/auth/login` | Log in, returns `{ token, username, fullName, role }` |

All endpoints below require `Authorization: Bearer <token>` except `/api/auth/**`.

### Vehicle APIs
| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/api/vehicles` | List vehicles — ADMIN sees all, USER sees only their own | USER/ADMIN |
| GET | `/api/vehicles/{id}` | Get vehicle by ID (ownership enforced for USER) | USER/ADMIN |
| GET | `/api/vehicles/number/{vehicleNumber}` | Get vehicle by number | USER/ADMIN |
| GET | `/api/vehicles?owner=John` | Search by owner name (ADMIN) | ADMIN |
| POST | `/api/vehicles` | Register vehicle — auto-linked to the caller's account if USER | USER/ADMIN |
| PUT | `/api/vehicles/{id}` | Update vehicle (ownership enforced for USER) | USER/ADMIN |
| DELETE | `/api/vehicles/{id}` | Delete vehicle (ownership enforced for USER) | USER/ADMIN |

**Register Vehicle (POST body):**
```json
{
  "vehicleNumber": "TS09AB1234",
  "ownerName": "Nivas Dopathi",
  "phoneNumber": "9876543210",
  "vehicleType": "Car"
}
```

---

### Parking Slot APIs (ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/slots` | List all slots |
| GET | `/api/slots/available` | Available slots only |
| GET | `/api/slots/{id}` | Get slot by ID |
| POST | `/api/slots` | Create slot |
| PUT | `/api/slots/{id}` | Update slot |
| DELETE | `/api/slots/{id}` | Delete slot |

**Create Slot (POST body):**
```json
{
  "slotNumber": "A-01",
  "slotType": "Standard"
}
```

---

### Booking APIs
| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/api/bookings` | ADMIN sees all, USER sees only bookings for their own vehicles | USER/ADMIN |
| GET | `/api/bookings/{id}` | Get booking by ID | USER/ADMIN |
| POST | `/api/bookings` | Create booking | USER/ADMIN |
| PUT | `/api/bookings/{id}` | Update booking status | USER/ADMIN |
| DELETE | `/api/bookings/{id}` | Cancel booking | USER/ADMIN |

**Create Booking (POST body):**
```json
{
  "vehicleId": 1,
  "slotId": 2
}
```

---

### Parking (Check-In / Check-Out) APIs (ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/parking/checkin` | Vehicle check-in |
| POST | `/api/parking/checkout` | Vehicle check-out + auto fee |
| GET | `/api/parking/history` | All parking history |
| GET | `/api/parking/history/vehicle/{vehicleId}` | History by vehicle |

**Check-In (POST body):**
```json
{
  "vehicleNumber": "TS09AB1234",
  "slotId": null
}
```
> `slotId` is optional. If null, system auto-assigns first available slot.

**Check-Out (POST body):**
```json
{
  "vehicleNumber": "TS09AB1234",
  "paymentMethod": "UPI"
}
```
> Fee is auto-calculated (₹20/hour, minimum ₹10). Payment is also auto-created.

---

### Payment APIs
| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/api/payments` | ADMIN sees all payments, USER sees only payments for their own vehicles | USER/ADMIN |
| GET | `/api/payments/{id}` | Get payment by ID | USER/ADMIN |
| POST | `/api/payments` | Process manual payment | ADMIN only |

---

### Report APIs (ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/occupancy?date=2025-06-01` | Daily occupancy report |
| GET | `/api/reports/revenue?startDate=2025-01-01&endDate=2025-12-31` | Revenue report |
| GET | `/api/reports/vehicle/{vehicleId}` | Parking history per vehicle |

---

## Fee Calculation
- **Rate:** ₹20 per hour
- **Minimum:** ₹10 (covers first ~30 min)
- **Formula:** `max(duration_hours × 20, 10)`

---

## Typical Workflow
1. **Register vehicle** → `POST /api/vehicles`
2. **Create parking slots** → `POST /api/slots`
3. *(Optional)* **Book a slot** → `POST /api/bookings`
4. **Check-in** → `POST /api/parking/checkin`
5. **Check-out** → `POST /api/parking/checkout` (fee auto-calculated & payment saved)
6. **View reports** → `GET /api/reports/revenue`

---

## Future Enhancements (from SRS)
- QR Code-based contactless entry
- RFID vehicle tracking
- Online payment gateway (Razorpay/Stripe)
- Mobile application (Android/iOS)
- AI-based slot prediction
- Analytics dashboard
