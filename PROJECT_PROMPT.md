# Project Prompt & Progress Log – Pageturner Bookstore

> This file stores the original project prompt and a running log of work.
> **Resume rule:** when the project is resumed, read this file first, then append a new entry to the
> "Session Log" and update the "Current Status" section.

---

## 1. Original Prompt (saved verbatim)

Act as a Senior Full Stack UI Developer.

I am developing an eCommerce Bookstore application as part of an AI-assisted development capstone project.

Build a modern, responsive bookstore website using React.js, HTML, CSS and Bootstrap.

Business requirements:

1. Customer login and registration.
2. Home page displaying book categories.
3. Browse books by category and brand.
4. Search and filter books.
5. Book details page with related products.
6. Shopping basket with add/remove/update quantity.
7. Customer order history.
8. Buy Again functionality.
9. Product recommendations based on order history.
10. Delivery address selection.
11. Gift points redemption.
12. Credit card and debit card payment options.
13. Order confirmation page.
14. Order cancellation within 48 hours, subject to eligibility.

Development instructions:

- Create reusable React components.
- Use a clean, professional bookstore design.
- Ensure responsive layouts.
- Use sample/mock data initially.
- Keep frontend API integration separate from UI components.
- Create appropriate pages and routing.
- Do not store sensitive payment card information.
- Organize the project into a maintainable folder structure.

Initially focus on the UI and navigation. Do not assume backend APIs already exist.

Provide the complete project structure and explain how to run the application locally.

### Standing instruction from the user
Save this prompt in a file and continue to update the file whenever the project is resumed.

---

## 2. Tech Stack

Frontend: React 18, Vite 5, React Router 6, Bootstrap 5, Bootstrap Icons. Backend (`backend/`): Java 21, Spring Boot 3.5, Spring Security + JWT, PostgreSQL (`bookstore_db`), Flyway, springdoc OpenAPI. The frontend talks to the API (only the payment gateway is still a mock).

## 3. Current Status

Requirement coverage (details in [`README.md`](README.md) feature map):

| # | Requirement | Status |
|---|-------------|--------|
| 1 | Login / registration | UI built (mock auth) |
| 2 | Home with categories | UI built |
| 3 | Browse by category & brand | UI built |
| 4 | Search & filter | UI built |
| 5 | Book details + related | UI built |
| 6 | Basket add/remove/update | UI built |
| 7 | Order history | UI built |
| 8 | Buy Again | UI built |
| 9 | Recommendations | UI built (mock logic) |
| 10 | Delivery address selection | UI built |
| 11 | Gift points redemption | UI built |
| 12 | Credit / debit card payment | UI built (no card data persisted) |
| 13 | Order confirmation | UI built |
| 14 | 48-hour cancellation | UI built (eligibility rule in `utils/orderUtils`) |

Update (Session 10): requirements 1-14 now run against the real backend and database (frontend wired in Phase 7). See README.md for how to run both.

Not yet done / next ideas (backend integration and secure auth were done in Sessions 4-10; automated tests and real payment tokenisation are still open):
- Real backend API integration (only `src/services/*` and `apiClient.js` need to change).
- Automated tests.
- Real payment provider hosted fields / tokenisation.
- Secure auth (hashed passwords, tokens) once a backend exists.

## 4. How to Run

```bash
npm install
npm run dev        # http://localhost:5173
npm run build
npm run preview
```
Demo login: `alex@example.com` / `password123`. Demo card: `4242 4242 4242 4242`.

## 5. Session Log

### Session 1 – Initial build
- Prompt above provided; full React/Vite UI scaffolded with mock services, contexts, pages and components.
- Structure and run instructions documented in [`README.md`](README.md).

### Session 2 – Prompt saved
- Created this file to preserve the original prompt and track progress across sessions.
- No application code changed.

### Session 3 – Fix blank homepage + complete homepage sections
- Asked: investigate why only the "Pageturner Books" title showed, fix without replacing generated code, and ensure the homepage has navbar, search, categories, featured books, related products and recommendations.
- Root cause: `Layout.jsx` used `useEffect(() => window.scrollTo(0, 0), [pathname])`. The arrow returned a value, which React treats as a cleanup function, so it threw `TypeError: destroy is not a function`. With no error boundary, the whole tree unmounted and left a blank page. Found by rendering the page in headless Chrome and reading the console; imports, routing and the build were all fine.
- Changes:
  - `src/components/layout/Layout.jsx`: effect body wrapped in braces (the fix).
  - `src/services/catalogService.js`: added `getTopRated(limit)`.
  - `src/pages/HomePage.jsx`: added a "Recommended for you" fallback (top-rated books) for guests and users with no orders, plus a "Related products" section based on the first bestseller.
- Verified: headless Chrome shows 0 console errors; hero, search, 6 categories, 17 book cards with generated covers; `npm run build` passes.

### Session 4 – Backend discovery & plan (no code written)
- Asked: inspect project before starting backend (Java 21 + Spring Boot, PostgreSQL `bookstore_db`, Swagger/OpenAPI, Git/GitHub); do NOT modify frontend files; no backend code yet.
- Findings:
  - No backend, SQL, `application.*`, Docker or git repo exists. Project root is the Vite frontend.
  - Toolchain present: JDK 21 (Temurin), Node, Git. Missing: Maven/Gradle, `psql` on PATH, Docker.
  - PostgreSQL service `postgresql-x64-19` is running on 5432 (`psql.exe` at `C:\Program Files\PostgreSQL\19\bin`). `bookstore_db` existence/credentials NOT verified.
  - Port 8080 is occupied by Apache `httpd` -> use another backend port (e.g. 8081).
  - Frontend mock/localStorage usage is confined to `src/services/*`, `src/data/mockData.js`, `CartContext` (see plan in chat for the full table).
- Proposed: add `backend/` folder next to the frontend (no existing files moved), Maven wrapper, Flyway migrations, Spring Security + JWT, springdoc OpenAPI, then wire `src/services/*` to the API and add a Vite `/api` proxy.
- Open decisions awaiting user: Maven vs Gradle, DB credentials handling, backend port, server-side cart or not, payment tokenisation approach, GitHub repo name/visibility.

### Session 5 – Backend Phase 0/1 (scaffold)
- Decisions approved by user: Maven wrapper, Spring Boot 3.x, basket stays in localStorage, single monorepo (private GitHub repo "bookstore"), backend port 8081, frontend edits allowed in Phase 7.
- Done:
  - `git init -b main` (no commit yet: git `user.name`/`user.email` not configured). Added `.gitattributes`; extended `.gitignore` (backend/target, .env, IDE files).
  - Created `backend/` (no frontend files changed): `pom.xml` (Spring Boot 3.5.16, Java 21, Web, Data JPA, Validation, PostgreSQL, Flyway, springdoc 2.8.17), `BookstoreApplication.java`, `application.yml` (port 8081, env-var DB config, `ddl-auto: validate`, Flyway on), `.env.example`, Maven wrapper (taken from start.spring.io), empty `db/migration/`.
  - Note: start.spring.io now only offers Boot 4.x, so the pom was written by hand for 3.5.16.
  - `mvnw clean package -DskipTests` succeeds (jar built).
- Not done / blocked:
  - First git commit (needs git identity).
  - GitHub repo (`gh` CLI not installed; needs user to create the repo or install gh).
  - Run against PostgreSQL and verify Swagger UI (needs DB username/password; set `DB_PASSWORD` env var). No Flyway migrations yet (Phase 2); `ddl-auto: validate` is fine with an empty schema until entities exist.
- Update (same session): PostgreSQL `bookstore_db` confirmed to exist (user `postgres`, empty, PG 19). Backend started with `DB_PASSWORD` set only as a process env var; connected OK; Tomcat on 8081; `/swagger-ui.html` and `/v3/api-docs` both return 200. Process stopped afterwards. Password is NOT stored in any file (verified by search).
- To run locally: `cd backend; $env:DB_PASSWORD="<password>"; .\mvnw.cmd spring-boot:run` then open http://localhost:8081/swagger-ui.html
- Git/GitHub done: repo-local identity set (`Inbakodi` + GitHub noreply email), first commit `4b59565`, remote `origin` = https://github.com/Inbakodi/bookstore.git, pushed `main` (tracking set). No secrets committed (.env ignored, password never written to a file).
- WARNING: the GitHub repo is currently PUBLIC (API reports private=false); user approved a private repo. User should switch it to private in GitHub Settings > General > Danger Zone, or confirm public is fine.
- Next: Phase 2 (Flyway schema + seed from mockData.js).

### Session 6 – Backend Phase 2 (Flyway schema + seed)
- Added migrations in `backend/src/main/resources/db/migration/`:
  - `V1__schema.sql`: categories, brands, books, users (BCrypt `password_hash`), addresses, orders (address snapshot + masked payment: method/brand/last4 only, with a CHECK that last4 is 0 or 4 digits), order_items (title/price snapshots), points_transactions (gift-points ledger). Money is NUMERIC(10,2).
  - `V2__seed_catalog.sql`: 6 categories, 5 brands, 24 books (identity ids 1..24 = mock ids b1..b24). Generated from `mockData.js`.
  - `V3__seed_demo_user_orders.sql`: demo user `alex@example.com` / `password123` (BCrypt hash), 2 addresses, 4 orders / 7 items with dates relative to migration time (so the 48h cancellation rule is demonstrable), points ledger. DEMO DATA ONLY - drop before production.
- Verified against `bookstore_db` (PostgreSQL 19): Flyway applied V1-V3 on a clean schema (dropped and re-ran to confirm); row counts 6/5/24/1/2/4/7/2; order totals and item sums consistent; ledger sums to `users.gift_points` (1250); card-number-length value rejected by the DB.
- Notes: Flyway warns PG 19 is newer than its tested max (17) - harmless so far. Entities/controllers not written yet; `ddl-auto: validate` will check entities against this schema in Phase 3.
- Next: Phase 3 (catalog API: entities, repositories, DTOs, controllers; search/filter/sort, related books, Swagger docs).

### Session 7 – Backend Phase 3 (catalog API)
- Added under `backend/src/main/java/com/pageturner/bookstore/`: `entity/` (Category, Brand, Book), `repository/` (Category/Brand/Book repos with entity graphs to avoid N+1, `BookSpecifications` for search), `dto/` (BookDto mirrors the frontend mock shape: `reviews`, `year`, `isNew`, `cover:[from,to]`; plus Category/Brand/Featured/PagedResponse), `service/CatalogService`, `controller/CatalogController`, `exception/GlobalExceptionHandler` (RFC 7807 problem+json), `config/OpenApiConfig` + `config/CorsConfig`. `application.yml` gained `app.cors.allowed-origins` (env `CORS_ALLOWED_ORIGINS`, default Vite on :5173).
- Endpoints (all GET, public): `/api/categories`, `/api/brands`, `/api/books` (q, category[], brand[], minPrice, maxPrice, minRating, sort=relevance|price-asc|price-desc|rating|title-asc, page, size<=100; returns `{items,page,size,totalElements,totalPages}`), `/api/books/{id}`, `/api/books/{id}/related`, `/api/books/featured`, `/api/books/top-rated`, `/api/books/by-ids?ids=1,2`.
- IDs are numeric (books 1..24 correspond to mock b1..b24); frontend Phase 7 must map `b9` -> `9` (BuyAgain/order items already use numeric book_id in DB).
- Verified live against PostgreSQL (jar run, Hibernate `ddl-auto: validate` passed): 24 books; search/brand/category/price/rating filters; all sort orders; paging; LIKE wildcards escaped (`q=%` -> 0); related ranking = frontend rule (author 3, category 2, brand 1, then rating); featured = 5 bestsellers / 4 new (matches mock); by-ids keeps order and skips unknown; errors are problem+json (404 unknown book, 400 bad sort / type / size / price range); CORS allows http://localhost:5173 and rejects other origins (403); `/v3/api-docs` lists all 8 paths. Server stopped afterwards.
- Not covered yet: automated tests (Phase 8). No auth yet, so all endpoints above are open by design (catalogue is public).
- Next: Phase 4 (auth: register/login/JWT/`/me`, address CRUD; Spring Security with BCrypt).

### Session 8 – Backend Phase 4 (authentication + addresses)
- New deps: `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` (Nimbus JWT; no hand-written filter). Config: `app.jwt.secret` (env `JWT_SECRET`, >= 32 bytes; if unset a random key is generated at startup with a WARN, so tokens die on restart - dev only) and `app.jwt.ttl` (`JWT_TTL`, default PT12H). Added to `.env.example`.
- Code: `security/` (JwtProperties, JwtService issues/decodes HS256 tokens with sub=userId, ProblemDetailSecurityHandlers for 401/403 problem+json), `config/SecurityConfig` (stateless, CSRF off since no cookies, BCrypt, public = catalogue GETs + register/login + Swagger/docs, everything else authenticated by default), `entity/` User, Address, PointsTransaction, `repository/` User/Address/PointsTransaction, `service/` AuthService + AccountService, `controller/` AuthController + AccountController, `dto/` Register/Login/Auth/User/Address(Request), `exception/` Conflict + InvalidCredentials, `GlobalExceptionHandler` now adds per-field `errors` map on validation failures.
- Endpoints: `POST /api/auth/register` (201, +200 welcome points + ledger row, 409 duplicate email case-insensitive), `POST /api/auth/login` (generic 401 for wrong email OR password, dummy-hash compare to equalise timing) -> `{token, tokenType:"Bearer", expiresIn, user:{id,name,email,giftPoints,addresses[]}}`; `GET /api/me`; `GET|POST /api/me/addresses`; `PUT|DELETE /api/me/addresses/{id}` (ownership-scoped: another user's id -> 404). Address defaults match the UI (label "Address", country "USA"). Swagger has a bearerAuth "Authorize" button.
- Verified live (jar + PostgreSQL): public vs protected routes; missing/garbage token -> 401 problem+json with `WWW-Authenticate: Bearer`; unknown path without token -> 401 (secure by default); login case-insensitive email; no password/hash in any response; wrong password and unknown email give identical 401; register -> 201 + 200 points; duplicate (different case) -> 409; invalid body -> 400 with `errors{name,email,password}`; address add/update/delete + validation; cross-user PUT/DELETE -> 404 and cross-user list is empty; CORS preflight for `Authorization` header from http://localhost:5173 OK; DB holds BCrypt hashes only (no plaintext); `JWT_SECRET` shorter than 32 bytes aborts startup; works with no secret (random key). Test user removed from DB afterwards (DB = seed data only).
- Known limits / decisions: JWT is stateless, so logout is client-side (discard token) and tokens cannot be revoked before expiry; no refresh tokens, rate limiting/lockout, email verification or password reset yet (Phase 8 hardening candidates). Gift points are read from `users.gift_points`; they are modified by orders in Phase 5. Password max 72 chars (BCrypt limit). No automated tests yet (Phase 8).
- Next: Phase 5 (orders: place order with server-side totals, list/detail, 48h cancellation with points refund, buy-again ids, recommendations, points ledger).

### Session 9 – Backend Phase 5 (orders, points, cancellation, recommendations)
- Migration `V4__orders_support.sql`: sequence `order_number_seq` (starts 100300, order ids `BK-<n>`) and the ledger reason `EARNED_REVERSAL`.
- Code: entities `Order`, `OrderItem`, `OrderStatus` (+ JPA converter), embeddables `ShippingAddress` (address snapshot) and `PaymentSummary` (method/brand/last4 only); `Book.decreaseStock/increaseStock`; `OrderRepository`, `BookRepository.lockAllByIdOrdered`, `UserRepository.findByIdForUpdate`, ledger sums; services `PricingRules`, `CancellationPolicy`, `OrderService`, `RecommendationService`; `OrderController`; DTOs `PlaceOrderRequest`, `OrderDto`, `RecommendationsDto`; `BusinessRuleException` -> HTTP 422; `ClockConfig`.
- Endpoints (all need a token): `POST /api/orders` (201), `GET /api/orders`, `GET /api/orders/{orderNumber}`, `POST /api/orders/{orderNumber}/cancel`, `GET /api/me/buy-again`, `GET /api/me/recommendations`.
- Rules enforced on the server, never trusted from the client:
  - Totals are recomputed from DB prices. The request carries only items, `addressId`, `pointsToRedeem` and `payment{method,brand,last4}`. Shipping is $4.99 under $35. 100 points = $1. 1 point is earned per whole dollar paid. Max redeemable = min(balance, order value).
  - Stock and the customer row are locked (books in id order to avoid deadlocks), so concurrent checkouts can't oversell or double-spend points. Same-book lines are merged; more than 20 of one book is rejected with 422.
  - An order fully covered by points needs no card and is stored as method `points`.
  - Cancellation allowed only while Processing and within 48h. It restores stock, refunds redeemed points (`REFUND`) and reverses earned points (`EARNED_REVERSAL`). Seed orders have no EARNED ledger rows, so cancelling one reverses 0 points (intended).
  - Card safety: `spring.jackson.deserialization.fail-on-unknown-properties: true`, so `cardNumber`, `cvv` or an expiry in a request gets a 400. `last4` must be exactly 4 digits. Only method/brand/last4 are stored.
  - Status codes: 400 invalid body, 401 no token, 404 another user's order (not 403, so existence isn't leaked), 422 business rule (stock, points, unknown book/address, cancellation not allowed).
- Recommendations: category weight 3, author 4, brand 1, plus rating/5, built from the user's purchase history; buy-again returns purchased book ids.
- Bug found and fixed during verification: merged duplicate lines were silently capped at 20 (an order for 20+20 was accepted as 20). It is now rejected with 422.
- Verified live (jar + PostgreSQL): history and eligibility of the 4 seed orders; placing an order (subtotal 36.97, discount 5.00, total 31.97, 31 points earned, balance 1250 -> 781); cancel restores stock and points to the exact start values; second cancel and cancelling a Shipped order -> 422; cross-user get/cancel -> 404 and another user's address -> 422; card fields -> 400; bad `last4`, empty basket, negative points, missing payment, bad method -> 400; unknown book, wrong address, over-stock, too many points, quantity over 20 -> 422; points-only order -> 201 with total 0 and no card; two parallel orders for the last 5 copies -> one 201 and one 422, stock never negative; the ledger reconciled to the balance. Unit tests: 12 pass (`PricingRulesTest`, `CancellationPolicyTest`). The DB was reset to seed state afterwards (Alex 1250 points, 24 books at stock 25, 4 orders).
- Not done yet: automated service/controller tests (Phase 8). Checkout still trusts the client's masked `payment` (Phase 6/7).
- Next: Phase 6 (payment stub) and Phase 7 (wire the frontend to the API).


### Session 10 – Phase 6 + 7 (payment stub folded in; frontend wired to the API)
- Decision: Phase 6 (payment stub) was merged into Phase 7. `paymentService` already keeps the card in the browser and returns only `{method, brand, last4}`, and the backend accepts and stores only those three fields, so no payment endpoint was added. It stays the one mock in the app (simulated gateway, decline demo for numbers ending `0002`).
- Frontend files changed (the edits approved for Phase 7):
  - `src/services/apiClient.js`: `fetch` client with bearer token (`api(path, {method, body, params, auth})`), `ApiError`, problem+json `detail` / per-field `errors` turned into readable messages, a 401 with a token clears the session and fires `bk:unauthorized`. A one-time cleanup removes the old mock `bk_users` / `bk_orders` and converts cart ids like `'b9'` to numbers (or drops them).
  - `authService` (login/register/logout/refresh/addAddress; token in `bk_token`, cached profile in `bk_session`), `catalogService` (categories and brands fetched once and cached; search returns the first page of up to 100), `orderService` (placeOrder sends items, addressId, pointsToRedeem and masked payment only; no totals), `paymentService` (no longer uses the removed `request` helper).
  - `AuthContext`: `updateUser` replaced by `refreshUser` and `addAddress`; re-syncs the profile on load; signs out on `bk:unauthorized`.
  - `CheckoutPage`, `OrderHistoryPage`, `OrderDetailPage`, `OrderConfirmationPage` (shows the server's `pointsEarned`), `BuyAgainPage`, and the 4 UI files that imported `mockData` (`BookDetailPage`, `BookListPage`, `FilterPanel`, `Footer`) now read categories and brands from the API.
  - `vite.config.js`: `/api` proxy to http://localhost:8081 for `dev` and `preview` (override with `VITE_API_PROXY_TARGET`). The proxy strips the `Origin` header: without that the backend's CORS check rejected requests forwarded from `vite preview` (port 4173) with 403. `README.md` updated.
  - `src/data/mockData.js` is now unused but was left in place as reference.
- Verified with a headless-Chrome run against the real backend and PostgreSQL (40/40 checks passed): home, list, filters, search, brands, detail and unknown-book error; anonymous calls send no token; protected-route redirect; wrong password message; login returns to the requested page; the 4 seed orders and 1,250 points; basket with numeric ids; checkout (server addresses, max points, card); the order request body held only items, addressId, pointsToRedeem and `{method, brand, last4}` (no card number, CVV, expiry or totals); card not in localStorage; basket cleared; points refreshed from the server (1250 -> 19); cancel restores points to 1,250; shipped order has no cancel button; buy-again and recommendations; a `0002` card is declined in the UI and never reaches the order API; a new address is saved on the server; the session survives a reload; a garbage token signs the user out; registration gives 200 points. The DB was reset to seed state afterwards. `npm run build` passes.
- Known limits: book search loads at most 100 books (no paging UI); the JWT is in localStorage (XSS-readable; httpOnly cookie is the production choice) and cannot be revoked before expiry; a stale basket price is corrected by the server at checkout, but the UI doesn't tell the user the price changed; no automated frontend tests.
- Next: Phase 8 (service and controller tests, backend README, optional GitHub Actions CI, hardening: login rate limiting, token revocation/refresh, password reset). The GitHub repo is still public.


### Session 11 – Phase 8 (tests, login rate limiting, backend README, CI)
- Tests: 57 backend tests pass (`.\mvnw.cmd test`). Added `src/test/java/.../api/` (`AuthAndAccountApiTest`, `CatalogApiTest`, `OrderApiTest`, helper `ApiTestSupport`) and `security/LoginAttemptLimiterTest`, next to the earlier pricing and cancellation unit tests.
  - The API tests start the whole app with the real security chain against a real PostgreSQL database named `bookstore_test` (created in this session; Docker is not installed, so no Testcontainers) and call it through MockMvc. Flyway cleans and re-migrates before every test, so tests are independent. `ApiTestSupport` refuses to run unless the JDBC URL contains `_test`, so the dev database `bookstore_db` cannot be wiped. Settings are in `src/test/resources/application-test.yml`; the password still comes only from `DB_PASSWORD`.
  - Covered: register/login/duplicates/validation, identical 401 for wrong password and unknown email, token required, address ownership (cross-user 404), catalogue search/filters/sort/paging/CORS, order totals, shipping, points, stock, card-field and totals rejection (400), every 422 rule, cross-user order 404, cancellation restoring stock and points exactly with the ledger reconciling, the 48h boundary (49h refused, 47h allowed), buy-again, recommendations, and three concurrency cases (last copies, same points spent twice, double cancel).
  - Sabotage check: temporarily removing the customer row lock and the 20-copy rule made exactly the matching tests fail; both were restored (`git checkout`).
  - Test-only mistake fixed: MockMvc encodes URL templates, so `%20` was sent as `%2520` and a search test failed. The API was right.
- Hardening: login rate limiting (`security/LoginAttemptLimiter`, `TooManyLoginAttemptsException`, 429 + `Retry-After` in `GlobalExceptionHandler`, wired into `AuthController.login`). 5 failures within 15 minutes for the same email + client address lock that pair for 15 minutes; a successful login clears the count; unknown emails count the same as known ones (no account discovery); keyed on email AND address so an attacker cannot lock a victim out from elsewhere. In memory (resets on restart, not shared across instances). Tunable with `app.login.max-failures`, `app.login.window`, `app.login.lockout`.
- Docs and CI: `backend/README.md` (run, env vars, API table, order rules, status codes, card safety, tests, database, limits). `.github/workflows/ci.yml`: backend tests against a Postgres 17 service container (throw-away CI-only password) and a frontend `npm ci` + `npm run build`. `backend/mvnw` was committed without the executable bit, so the Linux runner would have failed with "permission denied"; fixed with `git update-index --chmod=+x`. CI has NOT run yet (it runs on the first push to GitHub).
- Not done (still open): token revocation / refresh tokens, password reset and email verification, frontend automated tests, real payment provider, paging UI for the book list. The GitHub repo is still PUBLIC.
- Next: check the CI result on GitHub; optional extras (remove the demo-user migration before production, make the repo private).


<!-- Append new sessions below: "### Session N – <title>" with what was asked and what changed. -->
