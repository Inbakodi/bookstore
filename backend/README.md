# Pageturner backend

REST API for the Pageturner bookstore. Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security (JWT),
PostgreSQL, Flyway, springdoc OpenAPI. The React frontend in the parent folder talks to it through `/api`.

## Run

Prerequisites: JDK 21 and PostgreSQL with an empty database called `bookstore_db`. Maven is not needed: use the wrapper.

```powershell
cd backend
$env:DB_PASSWORD = "<your postgres password>"        # required; never commit it
$env:JWT_SECRET  = "<at least 32 random characters>" # optional in dev, see below
.\mvnw.cmd spring-boot:run                           # Linux/macOS: ./mvnw spring-boot:run
```

* API: http://localhost:8081 (port 8080 is often taken; change with `SERVER_PORT`)
* Swagger UI: http://localhost:8081/swagger-ui.html (use **Authorize** to paste a token from `POST /api/auth/login`)
* OpenAPI JSON: http://localhost:8081/v3/api-docs

On first start Flyway creates the schema and loads demo data (24 books, the demo customer `alex@example.com` /
`password123` with 1,250 gift points, 4 orders). **The demo customer is for development only: remove migration
`V3__seed_demo_user_orders.sql` (or delete that user) before any real deployment.**

### Configuration (environment variables)

| Variable | Default | Purpose |
|---|---|---|
| `DB_PASSWORD` | none, required | PostgreSQL password |
| `DB_URL` | `jdbc:postgresql://localhost:5432/bookstore_db` | JDBC URL |
| `DB_USERNAME` | `postgres` | PostgreSQL user |
| `JWT_SECRET` | random per start | HS256 signing key, at least 32 bytes. Without it a random key is used and **every restart signs everyone out**. Always set it outside local development. A value shorter than 32 bytes stops the server from starting. |
| `JWT_TTL` | `PT12H` | Token lifetime (ISO-8601) |
| `SERVER_PORT` | `8081` | HTTP port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Browser origins allowed to call `/api`. Not needed in dev when the Vite proxy is used. |

Failed-login limits can be tuned with `app.login.max-failures` (5), `app.login.window` (`PT15M`) and
`app.login.lockout` (`PT15M`).

## API overview

Errors are RFC 7807 `application/problem+json`. Validation errors (400) also carry a per-field `errors` map.
Everything not marked public needs `Authorization: Bearer <token>`.

| Method and path | Auth | Notes |
|---|---|---|
| `POST /api/auth/register` | public | 201, +200 welcome points. 409 if the email exists (case-insensitive) |
| `POST /api/auth/login` | public | 401 with one generic message for a wrong email or password. 429 + `Retry-After` after 5 failures in 15 min for the same email + address |
| `GET /api/categories`, `/api/brands` | public | |
| `GET /api/books` | public | `q`, `category` (repeatable), `brand` (repeatable), `minPrice`, `maxPrice`, `minRating`, `sort` = `relevance` \| `price-asc` \| `price-desc` \| `rating` \| `title-asc`, `page`, `size` (max 100) |
| `GET /api/books/{id}`, `/{id}/related`, `/featured`, `/top-rated`, `/by-ids?ids=1,2` | public | |
| `GET /api/me` | token | Profile, gift points, addresses |
| `GET/POST /api/me/addresses`, `PUT/DELETE /api/me/addresses/{id}` | token | Only the owner's addresses; someone else's id gives 404 |
| `POST /api/orders` | token | Place an order, 201 |
| `GET /api/orders`, `GET /api/orders/{orderNumber}` | token | Own orders only; someone else's gives 404 |
| `POST /api/orders/{orderNumber}/cancel` | token | Only while Processing and within 48 hours |
| `GET /api/me/buy-again`, `GET /api/me/recommendations?limit=4` | token | |

### Orders: what the server decides

`POST /api/orders` takes only `items[{bookId, quantity}]`, `addressId`, `pointsToRedeem` and a masked `payment`
`{method, brand, last4}`. Prices, shipping, discounts and totals are **never** read from the client.

* Subtotal comes from database prices. Shipping is $4.99 below $35, free from $35.
* 100 gift points = $1.00. You can redeem at most `min(balance, order value)`. One point is earned per whole dollar paid.
* Stock and the customer's row are locked in a fixed order, so parallel checkouts cannot oversell or spend the same points twice.
* More than 20 copies of one book (lines for the same book are merged) is refused.
* If points cover the whole order no card is needed and the payment is stored as method `points`.
* Cancelling returns the stock, refunds redeemed points (`REFUND`) and reverses points earned by that order (`EARNED_REVERSAL`).
  A cancelled order cannot be cancelled again.

Status codes: **400** malformed or invalid body, **401** no or bad token, **404** not found or not yours,
**409** duplicate email, **422** a business rule (out of stock, too many points, unknown book or address, cannot cancel), **429** login lockout.

### Card data

Card numbers, expiry dates and CVVs are never accepted or stored. Unknown JSON fields are rejected
(`fail-on-unknown-properties`), so a client that sends `cardNumber` or `cvv` gets a 400. Only `method`,
`brand` and `last4` (exactly 4 digits) are kept. A database CHECK constraint backs this up.

## Tests

```powershell
$env:DB_PASSWORD = "<your postgres password>"
.\mvnw.cmd test
```

* Unit tests: pricing, cancellation window, login limiter.
* API tests (`src/test/java/.../api`) start the whole application with the real security chain against a **real
  PostgreSQL database** and drive it through HTTP (MockMvc): auth, accounts, catalogue, orders, cancellation,
  buy-again, recommendations, CORS and concurrency.
* They need a database named **`bookstore_test`** (same server, same password):
  `CREATE DATABASE bookstore_test;`. Before every test the schema is wiped and rebuilt by Flyway, so the database
  name must contain `_test`: the tests refuse to run against anything else, so your dev data is safe.
  Override with `TEST_DB_URL` / `TEST_DB_USERNAME`.

## Database

Schema changes are Flyway migrations in `src/main/resources/db/migration` (`V1` schema, `V2` catalogue,
`V3` demo customer, `V4` order support). Hibernate only validates (`ddl-auto: validate`). Never edit a migration that
has been applied somewhere; add a new `V<n>__*.sql`. Money is `NUMERIC(10,2)`. Orders keep snapshots of the
delivery address, item titles and prices, so history stays correct when the catalogue changes.
Flyway prints a warning that PostgreSQL 19 is newer than the version it was tested with. That is harmless so far.

## Known limits

* Tokens are stateless: sign-out is client-side and a token cannot be revoked before it expires. There are no refresh tokens.
* The login limiter is in memory (resets on restart, not shared between several instances). Behind a reverse proxy,
  enable Spring's forwarded-headers support so the client address is the real one.
* No password reset or email verification.
* The payment gateway is simulated in the frontend; there is no payment provider integration.
