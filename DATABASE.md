# Database Guide (Microservices)

This project uses separate databases per service (database-per-service pattern).

## Do we need separate `.env` files?

Yes, in microservices it is best to keep config close to each service.

- `user-service/.env.example`
- `doctor-service/.env.example`
- `appointment-service/.env.example`
- `notification-service/.env.example` (this is now medical-record service)

Create your own `.env` from each `.env.example` if you want local per-service config files.

## Important note about Spring Boot and `.env`

Spring Boot reads **environment variables** directly.  
It does not automatically read `.env` files unless you use extra tooling.

So for now, use `.env.example` as a template and export vars in your terminal before starting services.

Example (PowerShell):

```powershell
$env:USER_DB_URL="jdbc:h2:mem:userdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
$env:DOCTOR_DB_URL="jdbc:h2:mem:doctordb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
$env:APPOINTMENT_DB_URL="jdbc:h2:mem:appointmentdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
$env:MONGODB_URI="mongodb://localhost:27017/doctor_appointment"
```

---

## Database per Service

### 1) `user-service`
- DB: H2 (in-memory by default)
- Config keys:
  - `USER_DB_URL`
  - `USER_DB_USERNAME`
  - `USER_DB_PASSWORD`
- Purpose:
  - users
  - credentials
  - roles

### 2) `doctor-service`
- DB: H2 (in-memory by default)
- Config keys:
  - `DOCTOR_DB_URL`
  - `DOCTOR_DB_USERNAME`
  - `DOCTOR_DB_PASSWORD`
- Purpose:
  - doctor profiles
  - available slots

### 3) `appointment-service`
- DB: H2 (in-memory by default)
- Config keys:
  - `APPOINTMENT_DB_URL`
  - `APPOINTMENT_DB_USERNAME`
  - `APPOINTMENT_DB_PASSWORD`
- Purpose:
  - booking records
  - appointment status (`BOOKED`, `CONFIRMED`, `CANCELLED`, `COMPLETED`)

### 4) `medical-record-service` (folder name: `notification-service`)
- DB: MongoDB
- Config key:
  - `MONGODB_URI`
- Purpose:
  - diagnosis
  - prescription
  - follow-up notes
  - records per user/appointment

---

## Integration Between Databases/Services

Services do **not** directly query each other’s databases.

Integration is done via API calls through service discovery:

- `appointment-service` calls `doctor-service` to validate and reserve/restore slot.
- `medical-record-service` stores records independently in MongoDB.
- `api-gateway` routes external calls to each service.
- `eureka-server` handles service registration/discovery.

This keeps coupling low and follows microservice best practices.

---

## Data Lifecycle

- H2 services are in-memory by default (`jdbc:h2:mem:*`), so data resets on restart.
- MongoDB data persists across restarts (as long as your Mongo instance is persistent).

If you want full persistence for all services, next step is migrating H2 services to MySQL/PostgreSQL.

---

## Quick Verification Checklist

1. Start MongoDB and set `MONGODB_URI`.
2. Start all services in order (Eureka -> Gateway -> user/doctor/appointment/medical-record).
3. Check health endpoints:
   - `http://localhost:8080/actuator/health`
   - `http://localhost:8083/api/appointments/health`
   - `http://localhost:8084/api/records/health`
4. Create a medical record from frontend or Postman.
5. Fetch records list and verify inserted document is returned.
