# Pageturner – Bookstore UI

A responsive eCommerce bookstore front end built with **React 18, Vite, React Router 6, Bootstrap 5** and Bootstrap Icons.
It runs entirely on **mock data** – no backend is required.

## Run locally

Prerequisite: Node.js 18+ (includes npm).

```bash
cd bookstore
npm install
npm run dev        # http://localhost:5173
```

Other scripts: `npm run build` (production build into `dist/`), `npm run preview` (serve the build).

**Demo login:** `alex@example.com` / `password123` (has orders, addresses and 1,250 gift points).
Or register a new account (receives 200 welcome points).
**Demo card:** `4242 4242 4242 4242`, any future expiry, any 3-digit CVV. A number ending `0002` simulates a decline.
To reset all mock data, clear this site's localStorage in the browser dev tools.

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

* **UI never talks to data directly** – pages call `src/services/*`. Each service returns Promises
  (with simulated latency) from `src/data/mockData.js`. To integrate a real API, change only the
  service files / `apiClient.js` (the function signatures are the contract).
* **State**: `AuthContext`, `CartContext` (persisted to localStorage), `ToastContext`.
* **Protected routes**: checkout, orders, order confirmation and Buy Again require sign-in (`ProtectedRoute`).
* **Payment security**: card number / expiry / CVV live only in the checkout component's memory state, are
  validated client-side (Luhn, expiry, CVV length), and are cleared after submission. They are never
  written to localStorage, URLs or logs. Only a masked summary (`brand`, `last4`, `method`) reaches the
  order record. In production use your payment provider's hosted fields / tokenisation (e.g. Stripe
  Elements) so raw card data never touches your code at all.
* **Mock-only caveat**: passwords are held in localStorage for the demo auth. A real backend must hash
  passwords and issue sessions/tokens.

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
    ├── data/mockData.js          # categories, brands, books, demo user, seed orders
    ├── services/                 # API layer (mock now, HTTP later)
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
