-- V1: core schema for the Pageturner bookstore.
-- Money is NUMERIC(10,2). Orders keep snapshots of address, item title/price and a masked payment
-- summary so history stays correct if the catalogue or address book changes later.
-- Card number / expiry / CVV are NEVER stored: only payment method, brand and last 4 digits.

CREATE TABLE categories (
    id          VARCHAR(30)  PRIMARY KEY,           -- slug used in URLs, e.g. 'fiction'
    name        VARCHAR(100) NOT NULL,
    icon        VARCHAR(50)  NOT NULL,              -- bootstrap-icons class
    description VARCHAR(255) NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0
);

CREATE TABLE brands (                                -- "brand" = publisher
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE books (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title          VARCHAR(200)  NOT NULL,
    author         VARCHAR(150)  NOT NULL,
    category_id    VARCHAR(30)   NOT NULL REFERENCES categories (id),
    brand_id       BIGINT        NOT NULL REFERENCES brands (id),
    price          NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    rating         NUMERIC(2,1)  NOT NULL DEFAULT 0 CHECK (rating BETWEEN 0 AND 5),
    review_count   INT           NOT NULL DEFAULT 0 CHECK (review_count >= 0),
    cover_from     VARCHAR(7)    NOT NULL,          -- generated cover gradient colours (#rrggbb)
    cover_to       VARCHAR(7)    NOT NULL,
    pages          INT           CHECK (pages > 0),
    published_year INT,
    description    TEXT          NOT NULL,
    stock          INT           NOT NULL DEFAULT 0 CHECK (stock >= 0),
    bestseller     BOOLEAN       NOT NULL DEFAULT FALSE,
    is_new         BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_books_category ON books (category_id);
CREATE INDEX idx_books_brand    ON books (brand_id);

CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,             -- BCrypt, never plain text
    gift_points   INT          NOT NULL DEFAULT 0 CHECK (gift_points >= 0),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_users_email_lower ON users (lower(email));

CREATE TABLE addresses (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    label       VARCHAR(50)  NOT NULL,
    full_name   VARCHAR(120) NOT NULL,
    line1       VARCHAR(200) NOT NULL,
    city        VARCHAR(100) NOT NULL,
    state       VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20)  NOT NULL,
    country     VARCHAR(100) NOT NULL,
    phone       VARCHAR(30),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_addresses_user ON addresses (user_id);

CREATE TABLE orders (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number    VARCHAR(20)   NOT NULL UNIQUE,   -- public id, e.g. BK-100231
    user_id         BIGINT        NOT NULL REFERENCES users (id),
    placed_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    status          VARCHAR(20)   NOT NULL CHECK (status IN ('Processing', 'Shipped', 'Delivered', 'Cancelled')),
    cancelled_at    TIMESTAMPTZ,
    subtotal        NUMERIC(10,2) NOT NULL CHECK (subtotal >= 0),
    shipping        NUMERIC(10,2) NOT NULL CHECK (shipping >= 0),
    points_used     INT           NOT NULL DEFAULT 0 CHECK (points_used >= 0),
    points_discount NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (points_discount >= 0),
    total           NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    -- delivery address snapshot
    ship_label       VARCHAR(50),
    ship_full_name   VARCHAR(120) NOT NULL,
    ship_line1       VARCHAR(200) NOT NULL,
    ship_city        VARCHAR(100) NOT NULL,
    ship_state       VARCHAR(100) NOT NULL,
    ship_postal_code VARCHAR(20)  NOT NULL,
    ship_country     VARCHAR(100) NOT NULL,
    ship_phone       VARCHAR(30),
    -- masked payment summary only (no PAN / expiry / CVV)
    payment_method  VARCHAR(10)   NOT NULL CHECK (payment_method IN ('credit', 'debit', 'points')),
    payment_brand   VARCHAR(30)   NOT NULL,
    payment_last4   VARCHAR(4)    NOT NULL DEFAULT '' CHECK (payment_last4 ~ '^([0-9]{4})?$')
);
CREATE INDEX idx_orders_user_placed ON orders (user_id, placed_at DESC);

CREATE TABLE order_items (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id   BIGINT        NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    book_id    BIGINT        NOT NULL REFERENCES books (id),
    title      VARCHAR(200)  NOT NULL,               -- snapshot at purchase time
    unit_price NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    quantity   INT           NOT NULL CHECK (quantity > 0)
);
CREATE INDEX idx_order_items_order ON order_items (order_id);
CREATE INDEX idx_order_items_book  ON order_items (book_id);

-- Gift points ledger (balance is cached in users.gift_points). points > 0 = earned, < 0 = redeemed.
CREATE TABLE points_transactions (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    order_id   BIGINT       REFERENCES orders (id),
    points     INT          NOT NULL CHECK (points <> 0),
    reason     VARCHAR(30)  NOT NULL CHECK (reason IN ('OPENING_BALANCE', 'WELCOME_BONUS', 'REDEEMED', 'EARNED', 'REFUND')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_points_user ON points_transactions (user_id, created_at DESC);
