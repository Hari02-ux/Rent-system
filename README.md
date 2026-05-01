# TrustRent

TrustRent is a production-oriented peer-to-peer asset rental platform scaffold with:

- Spring Boot REST APIs secured by JWT and Spring Security
- Hibernate Envers audit history for assets and booking lifecycle changes
- React frontend with FullCalendar-driven booking visibility
- Trust scoring based on booking behavior, reviews, condition handling, cancellations, and disputes

## Structure

- `backend/` Spring Boot application
- `frontend/` React + Vite application

## Highlights

- Stateless JWT authentication with BCrypt password hashing
- Role-based access control for `ADMIN`, `OWNER`, and `RENTER`
- Booking conflict detection to prevent double booking
- Deposit workflow with refund and penalty handling
- Audit-ready entities and immutable event log records
- Microservices-ready package boundaries and DTO-driven APIs

## Run

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Default Accounts

Seed data creates:

- `admin@trustrent.io / Admin@123`
- `owner@trustrent.io / Owner@123`
- `renter@trustrent.io / Renter@123`
