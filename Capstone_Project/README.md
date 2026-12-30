# EventPulse — Event Management & Ticket Booking System

A complete **Spring Boot Microservices + React JS + Spring Security + JWT + MySQL + Apache Kafka** capstone platform allowing organizers to create technical conferences and events, students to register and purchase tickets, receive **ZXing QR-code entry passes**, check in at venue gates, and track live booking & attendance reports.

## Architecture & Microservices

```
React JS (Vite) [:5173 / :3000]
        │
        ▼
  API Gateway [:8080]  ── CORS, routing, health aggregation
        │
        ├── AuthService         [:8081]  (MySQL: eventpulse_auth)         ── JWT, BCrypt, Roles
        ├── EventService        [:8082]  (MySQL: eventpulse_event)        ── Events, Categories, Search/Filter
        ├── OrganizerService    [:8083]  (MySQL: eventpulse_organizer)    ── Analytics, Reports, CSV Export
        ├── TicketService       [:8084]  (MySQL: eventpulse_ticket)       ── Bookings, ZXing QR Passes
        ├── PaymentService      [:8085]  (MySQL: eventpulse_payment)      ── UPI/Card/Bank/Wallet Checkout
        ├── CheckInService      [:8086]  (MySQL: eventpulse_checkin)      ── QR Validation, Duplicate Guard
        └── NotificationService [:8087]  (MySQL: eventpulse_notification) ── Kafka Event Inbox & Logs
                        │
                        ▼
               Apache Kafka [:9092] (KRaft)
```

### Apache Kafka Topics
| Topic | Producer | Consumers |
|---|---|---|
| `user.registered` | AuthService | NotificationService |
| `event.created` | EventService | OrganizerService, NotificationService |
| `booking.initiated` | TicketService | — |
| `payment.completed` / `payment.failed` | PaymentService | TicketService, NotificationService |
| `ticket.issued` | TicketService | OrganizerService, NotificationService |
| `checkin.completed` | CheckInService | TicketService, OrganizerService, NotificationService |

## Functional Modules Covered (9/9)
1. **User Registration and Login** — BCrypt + stateless HS256 JWT (`STUDENT`, `ORGANIZER`, `STAFF`, `ADMIN`)
2. **Event Creation and Management** — Full CRUD, draft/publish/cancel lifecycle, organizer ownership checks
3. **Event Category Management** — Create/update/delete categories with accent colors and slugs
4. **Event Search and Filtering** — Keyword, category, city, price cap, date range (JPA Specifications)
5. **Online Ticket Booking** — Seat reservation in `EventService`, booking lifecycle, free-event instant confirmation
6. **Payment Processing** — UPI, Card, Net Banking, Wallet + simulated failure toggle to test failure handling
7. **QR Code Ticket Generation** — Real PNG QR passes generated via **Google ZXing 3.5.3** (`GET /api/tickets/{code}/qr` + base64 inline pass)
8. **Event Check-in Management** — Gate desk scanner supporting raw ticket codes and full `EVENTPULSE|...` QR payloads with duplicate-entry blocking
9. **Booking and Attendance Reports** — Organizer KPI dashboard, attendee roster drawer, and downloadable CSV report (`GET /api/organizer/reports/events/{eventId}/csv`)

## Demo Accounts (auto-seeded by `AuthService`)
| Role | Email | Password |
|---|---|---|
| **Organizer** | `organizer@eventpulse.io` | `Organizer@123` |
| **Student** | `student@eventpulse.io` | `Student@123` |
| **Gate Staff** | `staff@eventpulse.io` | `Staff@123` |
| **Admin** | `admin@eventpulse.io` | `Admin@123` |

## Running the Project

### Option 1: Full Stack with Docker Compose (MySQL 8 + Apache Kafka + All Services + React)
```powershell
docker compose up --build
```
- **Frontend:** http://localhost:3000
- **API Gateway:** http://localhost:8080 (`GET /api/gateway/health`)
- **Swagger UIs:** http://localhost:8081/swagger-ui.html … http://localhost:8087/swagger-ui.html

### Option 2: Quick Local Dev Mode (Embedded H2 — No Docker Needed)
1. Install frontend dependencies once:
   ```powershell
   cd frontend
   npm install
   ```
2. Launch all 8 Spring Boot services (`local` profile) + React dev server:
   ```powershell
   .\scripts\start-local.ps1
   ```
   - **Frontend:** http://localhost:5173
   - **API Gateway:** http://localhost:8080

## Case Study End-to-End Walkthrough
1. Sign in as **Organizer** (`organizer@eventpulse.io`) → inspect KPIs or create a new technical conference in **Organizer → Create Event**.
2. Sign in as **Student** (`student@eventpulse.io`) → search/filter **India Cloud & AI Tech Conference 2027** → book tickets → complete UPI/Card checkout → view & print your **QR Entry Pass** in **My Tickets**.
3. Sign in as **Gate Staff** (`staff@eventpulse.io`) → open **Check-In** → paste the ticket code (e.g. `EVT-1-XXXXXXXX`) → verify **ENTRY GRANTED**. Re-scan the same code to verify duplicate-entry protection (**ENTRY DENIED**).
4. Return as **Organizer** → open **Reports & KPIs** → view the updated attendee roster and export the **CSV Attendance Report**.
