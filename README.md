# Pageturner – Bookstore UI

A responsive eCommerce bookstore built with **React 18, Vite, React Router 6, Bootstrap 5** and Bootstrap Icons,
backed by a **Spring Boot 3 / Java 21 / PostgreSQL** REST API in [`backend/`](backend/).

## Run locally

Prerequisites: Node.js 18+, JDK 21, PostgreSQL with an empty database `bookstore_db`.

**1. Backend** (http://localhost:8081, Swagger UI at `/swagger-ui.html`). Flyway creates the schema and seed data on first start.

```powershell
cd backend
$env:DB_PASSWORD = "<your postgres password>"      # never commit it
$env:JWT_SECRET  = "<at least 32 random characters>"  # optional in dev (a random key is used, which signs everyone out on restart)
.\mvnw.cmd spring-boot:run
```

**2. Frontend** (http://localhost:5173). Vite proxies `/api` to the backend, so no CORS setup is needed in dev.

```bash
npm install
npm run dev
```

Other scripts: `npm run build` (production build into `dist/`), `npm run preview` (serve the build, also proxies `/api`).
Use `VITE_API_PROXY_TARGET` to point the dev proxy at another backend, or `VITE_API_BASE_URL` to call an API directly
(then add the frontend origin to the backend's `CORS_ALLOWED_ORIGINS`).

**Demo login:** `alex@example.com` / `password123` (has orders, addresses and 1,250 gift points).
Or register a new account (receives 200 welcome points).
**Demo card:** `4242 4242 4242 4242`, any future expiry, any 3-digit CVV. A number ending `0002` simulates a decline
in the browser (the card is never sent to the backend).
The basket is kept in the browser's localStorage; everything else (catalogue, accounts, orders, points) lives in the database.

## Feature map

| # | Requirement | Where |
|---|-------------|-------|
| 1 | Login / registration | `pages/LoginPage`, `RegisterPage`, `context/AuthContext`, `services/authService` |
| 2 | Home with categories | `pages/HomePage`, `components/books/CategoryCard` |
| 3 | Browse by category & brand | `pages/BookListPage`, `components/books/FilterPanel` (state mirrored in URL) |
| 4 | Search & filter | Navbar search, search box + sort + price / rating filters on `BookListPage` |
| 5 | Details + related | `pages/BookDetailPage`, `catalogService.getRelatedBooks` |
| 6 | Basket | `pages/CartPage`, `components/cart/*`, `context/CartContext` |
| 7 | Order history | `pages/OrderHistoryPage`, `OrderDetailPage`, `components/orders/OrderCard` |
| 8 | Buy Again | `pages/BuyAgainPage`, "Buy again" on order pages |
| 9 | Recommendations | `orderService.getRecommendations` (category / author / brand affinity) – Home & Buy Again |
| 10 | Delivery address | `components/checkout/AddressSelector` |
| 11 | Gift points | `components/checkout/PointsRedemption` (100 pts = $1) |
| 12 | Credit / debit card | `components/checkout/PaymentForm`, `utils/cardUtils` |
| 13 | Confirmation | `pages/OrderConfirmationPage` |
| 14 | 48-hour cancellation | `utils/orderUtils.getCancellationEligibility` (must be *Processing* and < 48h old) |

## Architecture notes

* **UI never talks to data directly** – pages call `src/services/*`, which call the REST API through
  `apiClient.js` (`fetch` + bearer token, RFC 7807 errors turned into readable messages). A 401 from the server
  signs the user out. The server is the source of truth for prices, totals, stock, gift points and cancellation rules.
* **State**: `AuthContext`, `CartContext` (persisted to localStorage), `ToastContext`.
* **Protected routes**: checkout, orders, order confirmation and Buy Again require sign-in (`ProtectedRoute`).
* **Payment security**: card number / expiry / CVV live only in the checkout component's memory state, are
  validated client-side (Luhn, expiry, CVV length), and are cleared after submission. They are never
  written to localStorage, URLs or logs, and the API rejects them (400). Only a masked summary (`brand`,
  `last4`, `method`) is sent and stored. `paymentService` is the one remaining mock (a simulated gateway); in
  production use your payment provider's hosted fields / tokenisation (e.g. Stripe Elements) so raw card
  data never touches your code at all.
* **Auth**: passwords are BCrypt-hashed on the server; the JWT is kept in localStorage (readable by any XSS on
  this origin - prefer an httpOnly cookie in production). Tokens are not revocable before they expire.

## Folder structure

```
bookstore/
├── index.html
├── package.json
├── vite.config.js
└── src/
    ├── main.jsx                  # providers + router bootstrap
    ├── App.jsx                   # route table
    ├── styles/main.css           # theme & custom styles on top of Bootstrap
    ├── data/mockData.js          # original mock data (no longer used by the app; kept as reference)
    ├── services/                 # API layer (HTTP client + one service per area)
    │   ├── apiClient.js  authService.js  catalogService.js
    │   ├── orderService.js  paymentService.js  index.js
    ├── context/                  # AuthContext, CartContext, ToastContext
    ├── hooks/useAsync.js
    ├── utils/                    # constants, format, pricing, orderUtils, cardUtils
    ├── components/
    │   ├── common/   BookCover Rating Spinner EmptyState ErrorMessage QuantityInput StatusBadge PageHeader ConfirmModal
    │   ├── layout/   Layout Navbar Footer ProtectedRoute
    │   ├── books/    BookCard BookGrid BookSection CategoryCard FilterPanel
    │   ├── cart/     CartItem OrderSummary
    │   ├── checkout/ AddressSelector PointsRedemption PaymentForm
    │   └── orders/   OrderCard
    └── pages/        Home BookList BookDetail Cart Checkout OrderConfirmation OrderHistory OrderDetail BuyAgain Login Register NotFound
```
