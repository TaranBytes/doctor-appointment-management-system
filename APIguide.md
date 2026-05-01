# API Guide (Postman Showcase)

This guide lists all active APIs for the current system and a recommended Postman demo flow.

## Base URLs

- Gateway (use this for almost all tests): `http://localhost:8080`
- Eureka dashboard: `http://localhost:8761`

## Environment Setup (MongoDB)

Medical Record Service now uses MongoDB.

- Required env var: `MONGODB_URI`
- Example:
  - `mongodb://localhost:27017/doctor_appointment`
- Sample file:
  - `notification-service/.env.example`

Set `MONGODB_URI` in your terminal before starting services.

## Services Covered

1. `user-service` (JWT auth)
2. `doctor-service` (doctor listing + slots)
3. `appointment-service` (book/confirm/cancel)
4. `medical-record-service` (create/list records)

---

## Auth APIs (`user-service` via gateway)

### 1) Register (Public)

- Method: `POST`
- URL: `http://localhost:8080/user/api/auth/register`
- Headers: `Content-Type: application/json`
- Body:

```json
{
  "name": "Alice",
  "email": "alice@test.com",
  "password": "pass123",
  "role": "PATIENT"
}
```

- Expected: `200`/`201`, includes `token`

### 2) Login (Public)

- Method: `POST`
- URL: `http://localhost:8080/user/api/auth/login`
- Headers: `Content-Type: application/json`
- Body:

```json
{
  "email": "alice@test.com",
  "password": "pass123"
}
```

- Expected: `200`, includes `token`, `userId`, `role`

### Auth Header for Protected APIs

Use for all protected endpoints:

`Authorization: Bearer <JWT_TOKEN>`

---

## Doctor APIs (`doctor-service` via gateway)

### 3) List Doctors

- Method: `GET`
- URL: `http://localhost:8080/doctor/api/doctors`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, list of doctors with `availableSlots`

### 4) Get Doctor by ID

- Method: `GET`
- URL: `http://localhost:8080/doctor/api/doctors/1`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, single doctor record

---

## Appointment APIs (`appointment-service` via gateway)

### 5) Book Appointment

- Method: `POST`
- URL: `http://localhost:8080/appointment/api/appointments/book`
- Headers:
  - `Authorization: Bearer <JWT_TOKEN>`
  - `Content-Type: application/json`
- Body:

```json
{
  "userId": 1,
  "doctorId": 1,
  "appointmentTime": "2024-12-26 09:00",
  "patientName": "Alice",
  "patientEmail": "alice@test.com"
}
```

- Expected: `201`, response has status `BOOKED` and `id`

### 6) Confirm Appointment

- Method: `PATCH`
- URL: `http://localhost:8080/appointment/api/appointments/confirm/{appointmentId}`
- Example: `http://localhost:8080/appointment/api/appointments/confirm/1`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, status becomes `CONFIRMED`

### 7) Cancel Appointment

- Method: `DELETE`
- URL: `http://localhost:8080/appointment/api/appointments/cancel/{appointmentId}`
- Example: `http://localhost:8080/appointment/api/appointments/cancel/1`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, status becomes `CANCELLED`

### 8) Get All Appointments

- Method: `GET`
- URL: `http://localhost:8080/appointment/api/appointments`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, list of appointments

### 9) Appointment Health (Direct service)

- Method: `GET`
- URL: `http://localhost:8083/api/appointments/health`
- Expected: `200`

---

## Medical Record APIs (`medical-record-service` via gateway)

### 10) Create Medical Record

- Method: `POST`
- URL: `http://localhost:8080/records/api/records`
- Headers:
  - `Authorization: Bearer <JWT_TOKEN>`
  - `Content-Type: application/json`
- Body:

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

- Expected: `200`, returns created record with `id`

### 11) List All Records

- Method: `GET`
- URL: `http://localhost:8080/records/api/records`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, list of records

### 12) Get Records by User ID

- Method: `GET`
- URL: `http://localhost:8080/records/api/records/user/{userId}`
- Example: `http://localhost:8080/records/api/records/user/1`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, filtered list

### 13) Get Records by Appointment ID

- Method: `GET`
- URL: `http://localhost:8080/records/api/records/appointment/{appointmentId}`
- Example: `http://localhost:8080/records/api/records/appointment/1`
- Headers: `Authorization: Bearer <JWT_TOKEN>`
- Expected: `200`, filtered list

### 14) Medical Record Health (Direct service)

- Method: `GET`
- URL: `http://localhost:8084/api/records/health`
- Expected: `200`

---

## Infra Check APIs

### 15) Gateway Health

- Method: `GET`
- URL: `http://localhost:8080/actuator/health`

### 16) Eureka Registered Apps

- Method: `GET`
- URL: `http://localhost:8761/eureka/apps`
- Header: `Accept: application/json`

---

## Recommended Postman Demo Order

1. Register
2. Login
3. List doctors
4. Book appointment
5. Confirm appointment
6. Cancel appointment
7. Get all appointments
8. Create medical record
9. List records
10. Filter records by user/appointment

---

## Common Demo Notes

- If you get `401`, verify `Authorization: Bearer <token>` is present.
- Confirm works only for appointments in `BOOKED` state.
- Cancelled appointments cannot be reconfirmed by current business rules.
- Appointment data is in-memory (`H2`), so restarting `appointment-service` clears old appointments.
