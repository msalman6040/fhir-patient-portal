# FHIR Patient Portal

![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![FHIR R4](https://img.shields.io/badge/FHIR-R4-red)
![CI](https://github.com/msalman6040/fhir-patient-portal/actions/workflows/ci.yml/badge.svg)

A patient, practitioner, appointment and vitals system with a **real FHIR R4 API** — built with Spring Boot, secured with JWT, and backed by the same rules a real home care / clinic system has to enforce: **no double-booked practitioners or patients, and no appointment once a patient's authorized visits run out.**

I built this because healthcare is the field I know: before software I spent 7+ years in home care operations — scheduling, Medicaid/insurance coordination, EVV and authorized-hours tracking. This project turns that domain knowledge into code, and speaks the language US healthcare systems are required to speak: FHIR.

## Why FHIR matters

FHIR (Fast Healthcare Interoperability Resources) is the standard format US healthcare systems use to exchange patient data. Under the ONC's Cures Act rules, certified health IT has to expose FHIR R4 APIs — so a patient record built in one system can be read by another. In this project the same patients, practitioners, appointments and vitals that power the REST API and dashboard are also exposed as standards-compliant FHIR resources, serialized with the **HAPI FHIR** library, with real **LOINC** codes for vitals and **UCUM** units.

## Features

- **JWT auth** — register/login, BCrypt passwords, roles `PATIENT` / `PROVIDER` / `ADMIN`. A patient account linked to a patient record can only see its own data.
- **Patients** — full CRUD with validation, each with an embedded insurance **Coverage** (payer, member ID, authorized visits total/used, authorization expiry) and a remaining-visits check.
- **Practitioners** — CRUD with NPI validation (exactly 10 digits).
- **Appointments** — booking with two hard rules:
  - *No double-booking:* an overlapping appointment for the same practitioner **or** the same patient is rejected with `409 Conflict` (cancelled/no-show slots don't block).
  - *Authorized visits:* a successful booking consumes one authorized visit; booking with none left — or an expired authorization — is rejected with `422`. Cancelling refunds the visit.
  - Lifecycle: `SCHEDULED → COMPLETED / CANCELLED / NO_SHOW`.
- **Observations (vitals)** — blood pressure (systolic + diastolic), heart rate, SpO₂, temperature, weight, listed latest-first.
- **FHIR R4 API** — `Patient`, `Practitioner`, `Appointment`, `Observation` resources plus a `CapabilityStatement` at `/fhir/metadata`, all served as `application/fhir+json`.
- **Web dashboard** — a single-page UI served by the app: log in, browse patients, see appointments + vitals + remaining authorized visits, book an appointment.
- **Seed data** (dev profile) so the demo runs immediately.

## Tech stack

**Backend:** Java 17 · Spring Boot 3.3 · Spring Security (JWT, jjwt) · Spring Data JPA · Bean Validation · HAPI FHIR 7.4 (R4 structures)
**Data:** PostgreSQL 16 (prod) · H2 (dev/tests)
**Frontend:** plain HTML/JS served from Spring static resources (no build step)
**Tools:** Maven · Docker · docker-compose · GitHub Actions CI · JUnit 5 · MockMvc

## Architecture

```
controller/   REST + FHIR endpoints (thin)
service/      business rules: double-booking, authorized-visit gate, auth, patient access
repository/   Spring Data JPA
model/        Patient, Coverage (embedded), Practitioner, Appointment, Observation, AppUser
fhir/         FhirMapper (domain -> HAPI FHIR R4 resources), FhirController
security/     JWT issue/parse, auth filter, current-user / patient-access checks
dto/          request/response records with Bean Validation
```

## Run it

### Docker (PostgreSQL)

```bash
docker compose up --build
# app on http://localhost:8080
```

### Local (H2, seeded demo data)

```bash
mvn spring-boot:run
# dashboard on http://localhost:8080
```

### Seeded logins (dev profile)

| Role | Email | Password |
|---|---|---|
| Admin | `admin@demo.local` | `admin123` |
| Provider | `provider@demo.local` | `provider123` |
| Patient (Jane Doe) | `jane@demo.local` | `patient123` |

Seed data includes 2 practitioners (Family Medicine, Cardiology), 3 patients with coverage, a sample appointment and vitals.

## API

| Method | Endpoint | What it does |
|---|---|---|
| POST | `/api/auth/register` | Register (PATIENT or PROVIDER) |
| POST | `/api/auth/login` | Log in, returns JWT |
| POST/GET/PUT/DELETE | `/api/patients`, `/api/patients/{id}` | Patient CRUD |
| GET | `/api/patients/{id}/authorized-visits` | Remaining authorized visits + expiry |
| POST/GET/PUT/DELETE | `/api/practitioners`, `/api/practitioners/{id}` | Practitioner CRUD |
| POST | `/api/appointments` | Book (double-booking + authorized-visit rules) |
| GET | `/api/appointments/patient/{patientId}` | A patient's appointments |
| POST | `/api/appointments/{id}/cancel` | Cancel (frees slot, refunds visit) |
| PATCH | `/api/appointments/{id}/status` | Set COMPLETED / NO_SHOW / CANCELLED |
| POST | `/api/observations` | Record vitals |
| GET | `/api/observations/patient/{patientId}` | Vitals, latest first |

### FHIR R4

| Method | Endpoint | Returns |
|---|---|---|
| GET | `/fhir/metadata` | CapabilityStatement |
| GET | `/fhir/Patient` | Bundle of Patients |
| GET | `/fhir/Patient/{id}` | Patient (member ID as identifier) |
| GET | `/fhir/Practitioner/{id}` | Practitioner (NPI as identifier) |
| GET | `/fhir/Appointment/{id}` | Appointment (participants reference Patient/Practitioner) |
| GET | `/fhir/Observation/{id}` | Observation with LOINC code |

LOINC mapping: BP panel `85354-9` (systolic `8480-6`, diastolic `8462-4`) · Heart rate `8867-4` · SpO₂ `2708-6` · Temperature `8310-5` · Weight `29463-7`.

## Examples

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"provider@demo.local","password":"provider123"}' | jq -r .token)

curl -s localhost:8080/api/patients -H "Authorization: Bearer $TOKEN"

curl -s -X POST localhost:8080/api/appointments -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"patientId":1,"practitionerId":1,"start":"2026-01-10T10:00:00","durationMinutes":30,"reason":"Follow-up"}'

curl -s localhost:8080/fhir/Patient/1 -H "Authorization: Bearer $TOKEN"
```

## Testing

```bash
mvn test
```

Integration tests (MockMvc + H2) cover: unauthenticated requests rejected, login, patient create/get, practitioner NPI validation, double-booking by practitioner and by patient, cancelled appointments freeing the slot and refunding the visit, booking decrementing authorized visits, exhausted authorization rejected, observations, and FHIR Patient/Observation output (resource type, birth date, LOINC codes).

## Design decisions / what I learned

- **Double-booking is an overlap check, not an equality check** — two appointments clash if their time ranges intersect, and cancelled/no-show appointments are excluded so the slot can be reused.
- **Authorized visits are spent at booking, refunded at cancellation** — that mirrors how home care authorizations actually work: the visit is committed when scheduled, and only a cancellation gives it back. Completing or no-showing the visit keeps it spent.
- **FHIR mapping is a translation layer, not a second database** — one domain model, with `FhirMapper` projecting it onto HAPI FHIR resources. Blood pressure is the interesting case: FHIR models it as one Observation with two components, so the domain's `value`/`secondaryValue` pair maps to systolic/diastolic components under the `85354-9` panel code.
- **Patient access is enforced in the service layer** using the patient link on the JWT account, so both the REST and FHIR surfaces get the same rule.
