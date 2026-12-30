# EventPulse — Application Screenshots

Captured live from the running stack (React Vite frontend on `http://localhost:5173`, API Gateway on `http://localhost:8080`, all 7 Spring Boot microservices backed by MySQL 8.0, `KAFKA_ENABLED=false`).

## End-to-End Walkthrough

| # | Screenshot | Page / Flow |
|---|---|---|
| 01 | [01-home-hero.png](01-home-hero.png) | Home page hero banner, live stats (`5` events, `5` categories, `629` open seats), and search/filter bar |
| 02 | [02-events-catalog.png](02-events-catalog.png) | Event catalog grid with category chips, seat availability bars, and pricing |
| 03 | [03-event-detail.png](03-event-detail.png) | Event detail page (`India Cloud & AI Tech Conference 2027`) with schedule, venue, and booking card |
| 04 | [04-auth-login.png](04-auth-login.png) | JWT Sign In / Register page with quick demo account buttons (Student, Organizer, Gate Staff) |
| 05 | [05-payment-checkout.png](05-payment-checkout.png) | Secure payment checkout modal (`BKG-57294BDD`, UPI / Card / Bank / Wallet) |
| 06 | [06-my-tickets-qr-pass.png](06-my-tickets-qr-pass.png) | Student My Tickets wallet displaying issued ticket `EVT-1-F6D3A9BD` and QR preview |
| 07 | [07-full-qr-pass-modal.png](07-full-qr-pass-modal.png) | Full printable ZXing QR Entry Pass modal with Download QR and Print Pass actions |
| 08 | [08-payment-receipts.png](08-payment-receipts.png) | Student Payment Receipts tab showing completed transaction `TXN-04C5C086-6` (₹1,499 via UPI) |
| 09 | [09-checkin-entry-granted.png](09-checkin-entry-granted.png) | Gate Staff Check-In desk — first scan of `EVT-1-F6D3A9BD` (`ENTRY GRANTED`) |
| 10 | [10-checkin-duplicate-denied.png](10-checkin-duplicate-denied.png) | Gate Staff Check-In desk — duplicate scan blocked (`ENTRY DENIED`, HTTP 409) |
| 11 | [11-organizer-dashboard.png](11-organizer-dashboard.png) | Organizer Command Center KPIs, event report table, and all 7 microservices `UP` |
| 12 | [12-organizer-attendee-roster.png](12-organizer-attendee-roster.png) | Organizer Attendee Roster showing checked-in attendee (`CHECKED_IN`) and live health badges |
| 13 | [13-organizer-categories.png](13-organizer-categories.png) | Organizer Categories management tab |
| 14 | [14-notifications.png](14-notifications.png) | Notifications & Kafka Event Log page (Kafka disabled in local MySQL mode) |

## Gallery

### Home & Event Discovery
![Home Hero](01-home-hero.png)
![Events Catalog](02-events-catalog.png)
![Event Detail](03-event-detail.png)

### Authentication, Booking & QR Pass
![Sign In / Register](04-auth-login.png)
![Secure Payment Checkout](05-payment-checkout.png)
![My Tickets QR Pass](06-my-tickets-qr-pass.png)
![Full Printable QR Entry Pass](07-full-qr-pass-modal.png)
![Payment Receipts](08-payment-receipts.png)

### Gate Check-In & Duplicate Prevention
![Check-In Entry Granted](09-checkin-entry-granted.png)
![Check-In Duplicate Denied](10-checkin-duplicate-denied.png)

### Organizer Analytics, Categories & Notifications
![Organizer Dashboard](11-organizer-dashboard.png)
![Attendee Roster & Microservices Health](12-organizer-attendee-roster.png)
![Categories Management](13-organizer-categories.png)
![Notifications & Kafka Event Log](14-notifications.png)
