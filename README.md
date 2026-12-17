# 🏡 StaySphere — Hotel Booking & Dynamic Pricing Backend

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue?logo=postgresql)
![Spring Security](https://img.shields.io/badge/Security-JWT%20%2B%20RBAC-red?logo=springsecurity)
![Stripe](https://img.shields.io/badge/Payments-Stripe%20Checkout-635BFF?logo=stripe)
![OpenAPI](https://img.shields.io/badge/API%20Docs-Swagger%20UI-85EA2D?logo=swagger)

**StaySphere** is a production-inspired hotel booking platform backend built with **Java 17**, **Spring Boot 3.5**, **PostgreSQL**, **Spring Security (JWT + RBAC)**, and **Stripe Checkout**. It handles hotel and room management, 365-day inventory initialization, concurrency-safe bookings, dynamic multi-factor pricing, Stripe payment webhooks, and owner revenue analytics.

---

## ✨ Engineering Highlights

| Area | Implementation |
| :--- | :--- |
| **Concurrency & Overbooking Prevention** | Uses database-level locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) during booking initialization and inventory updates to prevent race conditions. |
| **Dynamic Pricing Engine** | Implements the **Strategy Design Pattern** (`PricingStrategy`) chaining Base, Surge, Occupancy, Urgency, and Holiday pricing rules, with scheduled minimum-price aggregation. |
| **Stateless Auth & RBAC** | Custom `JWTAuthFilter` with short-lived access tokens, HTTP-only cookie refresh tokens, BCrypt password hashing, and role-based access (`GUEST`, `HOTEL_MANAGER`). |
| **Stripe Checkout & Webhooks** | End-to-end payment lifecycle: Checkout Session creation, webhook signature verification, automatic booking confirmation, and refund support on cancellation. |
| **Standardized API & Error Handling** | Unified `ApiResponse<T>` wrapper via `@RestControllerAdvice` (`GlobalResponseHandler`, `GlobalExceptionHandler`) and Jakarta Bean Validation. |
| **Interactive API Docs** | Integrated **Springdoc OpenAPI / Swagger UI** with JWT Bearer auth support (`/api/v1/swagger-ui.html`). |
| **Testing** | Unit tests (JUnit 5 + Mockito) and integration tests using **Testcontainers (PostgreSQL)** and `MockMvc`. |

---

## 🏗️ System Architecture

```mermaid
flowchart TB
    Client["Client / Frontend / Swagger UI"] --> Security["Spring Security + JWTAuthFilter (RBAC)"]
    Security --> Controllers["REST Controllers (/api/v1/*)"]
    Controllers --> Services["Service Layer (Booking, Hotel, Room, Inventory, User)"]
    Services --> Pricing["Dynamic Pricing Engine (Strategy Pattern)"]
    Services --> Stripe["Stripe Checkout & Webhook Verification"]
    Services --> Repos["Spring Data JPA Repositories"]
    Repos --> DB[("PostgreSQL Database")]
```

---

## 💳 Booking & Payment Flow

```mermaid
sequenceDiagram
    actor Guest
    participant API as StaySphere API
    participant DB as PostgreSQL (Locked Inventory)
    participant Stripe as Stripe Checkout

    Guest->>API: POST /api/v1/bookings/init
    API->>DB: Lock & reserve room inventory
    DB-->>API: Inventory reserved (Booking: RESERVED)
    API-->>Guest: Booking ID

    Guest->>API: POST /api/v1/bookings/{bookingId}/addGuests
    API->>DB: Attach guests (Booking: GUESTS_ADDED)

    Guest->>API: POST /api/v1/bookings/{bookingId}/payments
    API->>Stripe: Create Checkout Session
    Stripe-->>API: Checkout URL
    API-->>Guest: Redirect to Stripe Checkout

    Guest->>Stripe: Complete Payment
    Stripe->>API: POST /api/v1/webhook/payment (checkout.session.completed)
    API->>DB: Verify signature & mark Booking CONFIRMED
```

---

## 💰 Dynamic Pricing Engine (Strategy Pattern)

Room prices are computed dynamically across a chain of pricing strategies and synchronized across future inventory dates via scheduled updates:

```mermaid
flowchart LR
    Base["BasePricingStrategy"] --> Surge["SurgePricingStrategy"]
    Surge --> Occupancy["OccupancyPricingStrategy"]
    Occupancy --> Urgency["UrgencyPricingStrategy"]
    Urgency --> Holiday["HolidayPricingStrategy"]
    Holiday --> Final["Final Dynamic Price"]
```

---

## 🗄️ Domain & Database Schema

```mermaid
erDiagram
    USER ||--o{ HOTEL : owns
    USER ||--o{ BOOKING : places
    USER ||--o{ GUEST : manages
    HOTEL ||--o{ ROOM : contains
    HOTEL ||--o{ HOTEL_MIN_PRICE : aggregates
    ROOM ||--o{ INVENTORY : tracks_daily
    ROOM ||--o{ BOOKING : booked_for
    BOOKING }o--o{ GUEST : includes

    USER {
        bigint id PK
        string email
        string name
        string roles
    }
    HOTEL {
        bigint id PK
        string name
        string city
        boolean active
    }
    ROOM {
        bigint id PK
        string type
        decimal basePrice
        int totalCount
        int capacity
    }
    INVENTORY {
        bigint id PK
        date date
        int bookedCount
        int reservedCount
        int totalCount
        decimal surgeFactor
        decimal price
        boolean closed
    }
    BOOKING {
        bigint id PK
        date checkInDate
        date checkOutDate
        int roomsCount
        decimal amount
        string bookingStatus
        string paymentSessionId
    }
```

---

## 🚀 REST API Endpoints

Base path: `/api/v1` — Interactive documentation available at `/api/v1/swagger-ui.html` (root `/api/v1/` redirects automatically).

### Authentication & Users
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | Public | Register a new user account |
| `POST` | `/auth/login` | Public | Authenticate and receive JWT access & refresh tokens |
| `POST` | `/auth/refresh` | Public | Refresh access token using HTTP-only cookie |
| `PATCH` | `/users/profile` | Authenticated | Update user profile details |
| `GET` | `/users/myBookings` | Authenticated | Retrieve current user's bookings |

### Hotel Discovery & Booking
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/hotels/search` | Public | Search available hotels by city, dates, and room count |
| `GET` | `/hotels/{hotelId}/info` | Public | Get hotel details and room availability |
| `POST` | `/bookings/init` | Authenticated | Initialize a booking and reserve inventory |
| `POST` | `/bookings/{bookingId}/addGuests` | Authenticated | Add guest details to a booking |
| `POST` | `/bookings/{bookingId}/payments` | Authenticated | Create a Stripe Checkout payment session |
| `POST` | `/bookings/{bookingId}/cancel` | Authenticated | Cancel a booking and trigger refund |
| `POST` | `/bookings/{bookingId}/status` | Authenticated | Check booking status |
| `POST` | `/webhook/payment` | Stripe Webhook | Handle Stripe payment confirmation events |

### Hotel Manager (`ROLE_HOTEL_MANAGER`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/admin/hotels` | Create a new hotel |
| `GET` | `/admin/hotels` | List all hotels owned by the current manager |
| `GET` | `/admin/hotels/{hotelId}` | Get hotel details |
| `PUT` | `/admin/hotels/{hotelId}` | Update hotel details |
| `DELETE` | `/admin/hotels/{hotelId}` | Delete a hotel |
| `PATCH` | `/admin/hotels/{hotelId}/activate` | Activate a hotel & initialize 365-day inventory |
| `GET` | `/admin/hotels/{hotelId}/bookings` | View all bookings for a hotel |
| `GET` | `/admin/hotels/{hotelId}/reports` | Generate revenue & booking reports |
| `POST` | `/admin/hotels/{hotelId}/rooms` | Add a room to a hotel |
| `GET` | `/admin/hotels/{hotelId}/rooms` | List all rooms in a hotel |
| `GET` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Get room details |
| `PUT` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Update room details & sync future prices |
| `DELETE` | `/admin/hotels/{hotelId}/rooms/{roomId}` | Delete a room |
| `GET` | `/admin/inventory/rooms/{roomId}` | View inventory for a room |
| `PATCH` | `/admin/inventory/rooms/{roomId}` | Bulk-update date-range inventory & surge pricing |

---

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.5.0, Spring MVC, Spring Data JPA, Hibernate
- **Security**: Spring Security, JWT (`jjwt` 0.12.6), BCrypt
- **Database**: PostgreSQL
- **Payments**: Stripe Java SDK (Checkout Sessions, Refunds, Webhooks)
- **API Docs**: Springdoc OpenAPI / Swagger UI
- **Utilities**: Lombok, ModelMapper, Jakarta Bean Validation
- **Testing & Build**: JUnit 5, Mockito, Testcontainers (PostgreSQL), Maven, Docker

---

## ⚙️ Local Setup & Running

### 1. Environment Variables

Set the following environment variables before running the application:

| Variable | Description | Example |
| :--- | :--- | :--- |
| `DATABASE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/staysphere` |
| `DATABASE_USERNAME` | PostgreSQL username | `postgres` |
| `DATABASE_PASSWORD` | PostgreSQL password (if required) | `postgres` |
| `JWT_SECRET_KEY` | Secret key for signing JWTs (min 32 chars) | `your-256-bit-secret-key-here` |
| `FRONTEND_URL` | Base URL for Stripe success/cancel redirects | `http://localhost:3000` |
| `STRIPE_SECRET_KEY` | Stripe API secret key | `sk_test_...` |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook signing secret | `whsec_...` |
| `PORT` | Server port (optional, defaults to `1010`) | `1010` |

### 2. Run with Maven

```bash
mvn spring-boot:run
```

Once running, open Swagger UI at:
`http://localhost:1010/api/v1/swagger-ui.html`

### 3. Run Unit Tests

```bash
mvn test -Dtest=UserServiceImplTest
```

*(Integration tests use Testcontainers and require Docker to be running.)*

### 4. Run with Docker

```bash
docker build -t staysphere-backend .
docker run -p 1010:1010 \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/staysphere \
  -e DATABASE_USERNAME=postgres \
  -e JWT_SECRET_KEY=your-256-bit-secret-key-here \
  -e FRONTEND_URL=http://localhost:3000 \
  -e STRIPE_SECRET_KEY=sk_test_... \
  -e STRIPE_WEBHOOK_SECRET=whsec_... \
  staysphere-backend
```

---

## 📂 Project Structure

```text
src/main/java/com/rishaad/staybooking/staysphere
├── advice          # GlobalResponseHandler & GlobalExceptionHandler
├── config          # MapperConfig, StripeConfig, OpenApiConfig
├── controller      # REST Controllers & Swagger root redirect
├── dto             # Request/Response DTOs with Jakarta Validation
├── entity          # JPA Entities & Enums
├── exception       # Custom domain exceptions
├── repository      # Spring Data JPA repositories & locking queries
├── security        # JWTAuthFilter, JWTService, AuthService, WebSecurityConfig
├── service         # Business logic & scheduled pricing updates
├── strategy        # Dynamic pricing Strategy Pattern implementations
└── util            # Application utilities
```

---

## 👨‍💻 Author

**Rishaad**
- GitHub: [@rishaadkhan](https://github.com/rishaadkhan)
- Email: `rishaad326@gmail.com`
