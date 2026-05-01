# 🏥 Doctor Appointment System — Complete Microservices

> Spring Boot 3.2 · Spring Cloud 2023 · Java 17 · JWT · H2 · OpenFeign

---

## 📐 Architecture Overview

```
Client (Postman / Browser)
         │
         ▼ :8080
  ┌─────────────────┐
  │   API Gateway   │  ← Validates JWT on every request
  │  (JwtAuthFilter)│
  └────────┬────────┘
           │  lb:// (Eureka discovery)
    ┌──────┼─────────────────────────┐
    ▼      ▼         ▼               ▼
 :8081  :8082     :8083           :8084
User  Doctor  Appointment   Medical Record
  JWT    H2    Feign→Doctor    Console log
  H2   Seed   Feign→Notify
         ↑ all register with ↑
         ┌────────────────────┐
         │   Eureka  :8761    │
         └────────────────────┘
```

---

## 📁 Full Structure

```
doctor-appointment-system/
├── eureka-server/          :8761
├── api-gateway/            :8080  (JWT filter)
├── user-service/           :8081  (register/login/JWT)
├── doctor-service/         :8082  (doctors + slots)
├── appointment-service/    :8083  (book/confirm/cancel)
└── notification-service/   :8084  (now runs as medical-record-service)
```

---

## ▶️ Mac Setup

### 1. Install Java 17
```bash
brew install openjdk@17
echo 'export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
java -version   # must show 17
```

### 2. Install Maven
```bash
brew install maven
mvn -version
```

### 3. Build All Services (once)
```bash
cd doctor-appointment-system
for svc in eureka-server api-gateway user-service doctor-service appointment-service notification-service; do
  echo "Building $svc..."
  (cd $svc && mvn clean install -DskipTests -q)
done
echo "All built!"
```

### 4. MongoDB URI (Medical Record Service)
Set environment variable before running services:
```bash
export MONGODB_URI="mongodb://localhost:27017/doctor_appointment"
```
Or copy `notification-service/.env.example` and use the same value in your shell.

---

## 🚀 Start Order (6 terminals)

```bash
# Terminal 1 - FIRST
cd eureka-server && mvn spring-boot:run

# Terminal 2
cd api-gateway && mvn spring-boot:run

# Terminal 3
cd user-service && mvn spring-boot:run

# Terminal 4
cd doctor-service && mvn spring-boot:run

# Terminal 5
cd appointment-service && mvn spring-boot:run

# Terminal 6
cd notification-service && mvn spring-boot:run   # registers as medical-record-service
```

✅ Verify all 5 services appear at: http://localhost:8761

---

## 💻 Frontend (React)

```bash
# Terminal 7
cd frontend
npm install
npm run dev
```

Open: `http://localhost:5173` (or the next free port shown by Vite, e.g. `5174`)

The frontend talks to the gateway on `http://localhost:8080` and includes:
- register/login
- doctor list + slot booking
- appointment list + cancel
- medical record create/list

---

## 🔬 Postman Test Flow

All calls go through the Gateway on port **8080**.

### 1. Register
POST `http://localhost:8080/user/api/auth/register`
```json
{ "name":"Alice", "email":"alice@test.com", "password":"pass123", "role":"PATIENT" }
```
→ Copy the `"token"` from the response.

### 2. List Doctors
GET `http://localhost:8080/doctor/api/doctors`
Header: `Authorization: Bearer <token>`
→ 4 doctors are pre-seeded. Note a slot (e.g. `"2024-12-26 09:00"`) for booking.

### 3. Book Appointment
POST `http://localhost:8080/appointment/api/appointments/book`
Header: `Authorization: Bearer <token>`
```json
{
  "userId": 1,
  "doctorId": 1,
  "appointmentTime": "2024-12-26 09:00",
  "patientName": "Alice",
  "patientEmail": "alice@test.com"
}
```
→ 201 Created.

### 4. Try Double Booking (same slot again)
→ 409 Conflict: "Slot already booked"

### 5. View All Appointments
GET `http://localhost:8080/appointment/api/appointments`
Header: `Authorization: Bearer <token>`

### 6. Cancel Appointment
DELETE `http://localhost:8080/appointment/api/appointments/cancel/1`
Header: `Authorization: Bearer <token>`
→ Slot restored to doctor, cancellation email printed.

### 7. Confirm Appointment
PATCH `http://localhost:8080/appointment/api/appointments/confirm/1`
Header: `Authorization: Bearer <token>`
→ Status becomes `CONFIRMED`.

### 8. Create Medical Record
POST `http://localhost:8080/records/api/records`
Header: `Authorization: Bearer <token>`
```json
{
  "appointmentId": 1,
  "userId": 1,
  "doctorId": 1,
  "diagnosis": "General checkup done",
  "prescription": "Vitamin tablets for 5 days",
  "followUpDate": "2026-05-10",
  "notes": "No complications"
}
```

---

## 🔐 JWT Reference

- **Public (no token needed):** POST /user/api/auth/register, POST /user/api/auth/login
- **All others:** require `Authorization: Bearer <token>` header
- Token expires in **24 hours**. Login again to refresh.

---

## 🧭 Suggested 4-Service Demo Scope

For presentation, you can frame the system as these 4 core services:
- doctor-service (discover doctors + available slots)
- appointment-service (book, confirm, cancel)
- user-service (JWT authentication)
- medical-record-service (implemented, path prefix `/records`)

Recommended `medical-record-service` responsibilities:
- store visit summary/diagnosis after confirmed appointment
- store prescription and follow-up notes
- expose patient history by user ID / appointment ID

---

## ⚠️ Common Errors

| Error | Fix |
|-------|-----|
| Port XXXX already in use | `lsof -i :XXXX` then `kill -9 <PID>` |
| 401 on every request | Paste full token; check `Bearer ` prefix |
| Connection refused (Appointment→Doctor) | Ensure doctor-service is running & in Eureka |
| Maven not found | `brew install maven && source ~/.zshrc` |
| H2 data lost on restart | Expected — H2 is in-memory; doctor data re-seeds automatically |
| Gateway WebFlux conflict | Never add `spring-boot-starter-web` to api-gateway pom |

---

## 📊 Port Reference

| Service | Port |
|---------|------|
| Eureka | 8761 |
| Gateway | 8080 |
| User | 8081 |
| Doctor | 8082 |
| Appointment | 8083 |
| Medical Record | 8084 |
