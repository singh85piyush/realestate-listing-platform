# Real Estate Listing Platform

A full-stack real estate application that lets buyers browse properties and submit offers, and agents manage their own listings and respond to incoming offers.

## Technology stack

- **Frontend:** Angular 21, TypeScript, HTML and CSS
- **Backend:** Java 17, Spring Boot 4.2.0, Spring Web, Spring Security, Spring Data JPA
- **Database:** MySQL 8.0, Hibernate ORM and Flyway
- **Authentication:** JWT bearer tokens (HS256) and BCrypt password hashing
- **Testing:** JUnit 5 and Spring Boot integration tests
- **Build tools:** Maven and npm

## Features

### Public property catalogue

- Paginated property cards with city, price, amenities, listing status and agent details
- Filters for city, minimum price, maximum price, listing status and amenity
- Property details available through the REST API

### Buyer

- Sign in and sign out
- Submit offers on active listings
- View own offers and their pending, accepted or rejected status

### Agent

- Create listings and edit owned, non-sold listings
- Choose cities and amenities loaded from the database
- View incoming offers on owned listings
- Accept or reject pending offers

### Business rules

- Protected endpoints enforce buyer and agent roles and listing ownership.
- Listing updates carry a version number; stale updates are rejected with HTTP 409.
- Offer acceptance is transactional: a single offer is accepted, other pending offers on that listing are rejected, and the listing becomes SOLD.
- Pessimistic database locking coordinates competing acceptance requests.

## Project structure

```text
assignment/
├── README.md
├── realestate-api/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/habulus/realestate/
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── exception/
│       │   │   ├── repository/
│       │   │   ├── security/
│       │   │   └── service/
│       │   └── resources/
│       │       ├── application.properties
│       │       └── db/migration/
│       └── test/java/com/habulus/realestate/
└── realestate-ui/
    ├── angular.json
    ├── package.json
    └── src/
        ├── app/
        ├── proxy.conf.json
        └── styles.css
```

## Prerequisites

- JDK 17 and Maven 3.9.x
- MySQL Server 8.0
- Node.js 24 LTS and npm
- Two terminal windows (examples below use Windows PowerShell)

## Local setup

### 1. Create the databases

Connect to MySQL and run:

```sql
CREATE DATABASE IF NOT EXISTS realestate_db;
CREATE DATABASE IF NOT EXISTS realestate_test_db;
```

Ensure your local MySQL account has access to both schemas. Flyway runs the schema and seed migrations automatically; no manual table creation is required.

### 2. Configure and run the backend

From the repository root, open PowerShell:

```powershell
cd realestate-api
```

Check `src/main/resources/application.properties` for the datasource username and environment variable placeholders. Configure these for your local MySQL account. Do not commit a real database password. If the datasource password is configured as `${DB_PASSWORD}`, set it in this terminal:

```powershell
$env:DB_PASSWORD = Read-Host "MySQL password"
```

Generate a local Base64-encoded 32-byte JWT secret and set passwords for the seeded development accounts:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:DEMO_AGENT_PASSWORD = Read-Host "Choose an agent demo password (at least 12 characters)"
$env:DEMO_BUYER_PASSWORD = Read-Host "Choose a buyer demo password (at least 12 characters)"
```

Start the application:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081 --spring.profiles.active=demo"
```

Backend: http://localhost:8081

The demo profile initializes disabled seeded accounts with BCrypt password hashes on first use. Reusing an existing database does not automatically reset previously initialized passwords; use the passwords originally configured for that database.

### 3. Run the frontend

In a second PowerShell window, from the repository root:

```powershell
cd realestate-ui
npm.cmd ci
npm.cmd start -- --proxy-config src/proxy.conf.json
```

Open http://localhost:4200.

The Angular development proxy forwards requests under `/api/**` to the backend on port 8081. Both processes must be running. The proxy is for local development, not a production deployment configuration.

### 4. Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Agent | rahul@example.com | Locally configured agent demo password |
| Agent | priya@example.com | Locally configured agent demo password |
| Buyer | amit@example.com | Locally configured buyer demo password |
| Buyer | sneha@example.com | Locally configured buyer demo password |
| Buyer | vikram@example.com | Locally configured buyer demo password |

JWTs are retained in Angular application memory for the active session; refreshing the browser requires signing in again.

## API overview

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | `/api/auth/login` | Public |
| GET | `/api/reference` | Public |
| GET | `/api/listings` | Public |
| GET | `/api/listings/{id}` | Public |
| POST | `/api/listings` | Agent |
| PUT | `/api/listings/{id}` | Owning agent |
| POST | `/api/offers` | Buyer |
| GET | `/api/offers/mine` | Authenticated buyer or agent |
| PATCH | `/api/offers/{listingId}/{offerId}/accept` | Owning agent |
| PATCH | `/api/offers/{listingId}/{offerId}/reject` | Owning agent |

Example listing query:

```text
GET /api/listings?city=Pune&maxPrice=10000000&page=0&size=10
```

Other supported filters include `minPrice`, `status` and `amenityId`. Pagination uses zero-based page numbers.

Login request:

```json
{
  "email": "vikram@example.com",
  "password": "<your locally configured buyer password>"
}
```

Send authenticated requests with the header `Authorization: Bearer <token>`.

Create-listing request:

```json
{
  "title": "Modern Apartment",
  "description": "Apartment with premium facilities",
  "cityId": 5,
  "askingPrice": 9200000,
  "amenityIds": [1, 2]
}
```

For an update, include the current listing version and the nested listing request:

```json
{
  "version": 0,
  "listing": {
    "title": "Modern Apartment",
    "description": "Updated property description",
    "cityId": 5,
    "askingPrice": 9500000,
    "amenityIds": [1, 2]
  }
}
```

Fetch `/api/reference` first to confirm valid city and amenity IDs.

Create-offer request:

```json
{
  "listingId": 15,
  "offerAmount": 7800000
}
```

Use an active listing ID when testing offer submission.

## Automated tests

The integration test class uses a random server port and the separate MySQL schema `realestate_test_db`. Ensure that schema exists and that the backend environment variables and demo passwords are configured in the terminal. Use the original demo passwords if the test database has already been initialized.

From `realestate-api`:

```powershell
mvn "-Dtest=RealEstateApiIntegrationTest" test
```

The three tests cover:

1. Filtering listings by city and maximum price.
2. Rejecting stale listing updates and forbidding buyer listing creation.
3. Concurrent offer acceptance, ensuring exactly one accepted offer, one rejected offer and a SOLD listing.

Verified local run (12 December 2026): **3 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS.**

The tests create records in the test schema; they do not require deleting the demo database.

## Frontend production build

From `realestate-ui`:

```powershell
npm.cmd run build
```

Generated frontend files are placed under `dist/`. For deployment, serve the built frontend with a reverse proxy or configure an appropriate backend API origin.

## Demo walkthrough

1. Browse the public catalogue and filter by city, price or amenity.
2. Log in as an agent, create a listing, then edit its asking price.
3. Log out and sign in as a buyer.
4. Submit an offer on an active listing and open **My Offers**.
5. Sign back in as the owning agent, open **Incoming Offers** and accept or reject the pending offer.
6. Verify the resulting offer status and, after acceptance, the SOLD listing.

## Security and configuration

This repository is intended for a local assessment demo. Keep credentials and JWT signing secrets outside source control. Never commit real passwords, JWT tokens, database dumps containing credentials, or local environment files. The demo profile is for development only.

## Author

Piyush Kumar
