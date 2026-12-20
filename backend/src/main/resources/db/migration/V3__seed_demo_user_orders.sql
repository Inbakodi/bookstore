-- V3: demo customer, addresses, orders and points (generated from mockData.js).
-- Demo login: alex@example.com / password123 (BCrypt hash below). Demo data only - remove for production.
-- Order dates are relative to migration time so the 48-hour cancellation rule can be demonstrated.

INSERT INTO users (name, email, password_hash, gift_points) VALUES ('Alex Morgan', 'alex@example.com', '$2a$10$mGJjFKoRWCbFGAglof9iWuDPadhoyFBjNuUhrrgJn9RCfiR7UDUGG', 1250);

-- Opening balance = current balance + points already redeemed on seed orders, so the ledger sums to users.gift_points.
INSERT INTO points_transactions (user_id, points, reason) SELECT id, gift_points + 500, 'OPENING_BALANCE' FROM users WHERE email = 'alex@example.com';

INSERT INTO addresses (user_id, label, full_name, line1, city, state, postal_code, country, phone) VALUES
  ((SELECT id FROM users WHERE email = 'alex@example.com'), 'Home', 'Alex Morgan', '42 Willow Lane', 'Portland', 'OR', '97201', 'USA', '555-0134'),
  ((SELECT id FROM users WHERE email = 'alex@example.com'), 'Work', 'Alex Morgan', '800 Market Street, Suite 12', 'Portland', 'OR', '97204', 'USA', '555-0178');

INSERT INTO orders (order_number, user_id, placed_at, status, subtotal, shipping, points_used, points_discount, total, ship_label, ship_full_name, ship_line1, ship_city, ship_state, ship_postal_code, ship_country, ship_phone, payment_method, payment_brand, payment_last4)
VALUES ('BK-100231', (SELECT id FROM users WHERE email = 'alex@example.com'), now() - interval '6 hours', 'Processing', 38.97, 0.00, 0, 0.00, 38.97, 'Home', 'Alex Morgan', '42 Willow Lane', 'Portland', 'OR', '97201', 'USA', '555-0134', 'credit', 'Visa', '4242');
INSERT INTO order_items (order_id, book_id, title, unit_price, quantity) VALUES
  ((SELECT id FROM orders WHERE order_number = 'BK-100231'), 9, 'Starfall Protocol', 18.99, 1),
  ((SELECT id FROM orders WHERE order_number = 'BK-100231'), 21, 'Pip and the Paper Moon', 9.99, 2);

INSERT INTO orders (order_number, user_id, placed_at, status, subtotal, shipping, points_used, points_discount, total, ship_label, ship_full_name, ship_line1, ship_city, ship_state, ship_postal_code, ship_country, ship_phone, payment_method, payment_brand, payment_last4)
VALUES ('BK-100198', (SELECT id FROM users WHERE email = 'alex@example.com'), now() - interval '72 hours', 'Shipped', 15.99, 4.99, 0, 0.00, 20.98, 'Work', 'Alex Morgan', '800 Market Street, Suite 12', 'Portland', 'OR', '97204', 'USA', '555-0178', 'debit', 'Mastercard', '4444');
INSERT INTO order_items (order_id, book_id, title, unit_price, quantity) VALUES
  ((SELECT id FROM orders WHERE order_number = 'BK-100198'), 5, 'The Midnight Ledger', 15.99, 1);

INSERT INTO orders (order_number, user_id, placed_at, status, subtotal, shipping, points_used, points_discount, total, ship_label, ship_full_name, ship_line1, ship_city, ship_state, ship_postal_code, ship_country, ship_phone, payment_method, payment_brand, payment_last4)
VALUES ('BK-100077', (SELECT id FROM users WHERE email = 'alex@example.com'), now() - interval '960 hours', 'Delivered', 54.98, 0.00, 500, 5.00, 49.98, 'Home', 'Alex Morgan', '42 Willow Lane', 'Portland', 'OR', '97201', 'USA', '555-0134', 'credit', 'Visa', '4242');
INSERT INTO order_items (order_id, book_id, title, unit_price, quantity) VALUES
  ((SELECT id FROM orders WHERE order_number = 'BK-100077'), 18, 'Clean Interfaces', 29.99, 1),
  ((SELECT id FROM orders WHERE order_number = 'BK-100077'), 17, 'Build Once, Scale Twice', 24.99, 1);

INSERT INTO orders (order_number, user_id, placed_at, status, subtotal, shipping, points_used, points_discount, total, ship_label, ship_full_name, ship_line1, ship_city, ship_state, ship_postal_code, ship_country, ship_phone, payment_method, payment_brand, payment_last4)
VALUES ('BK-099950', (SELECT id FROM users WHERE email = 'alex@example.com'), now() - interval '2160 hours', 'Delivered', 32.49, 4.99, 0, 0.00, 37.48, 'Home', 'Alex Morgan', '42 Willow Lane', 'Portland', 'OR', '97201', 'USA', '555-0134', 'credit', 'Visa', '4242');
INSERT INTO order_items (order_id, book_id, title, unit_price, quantity) VALUES
  ((SELECT id FROM orders WHERE order_number = 'BK-099950'), 1, 'The Lantern Keeper', 16.99, 1),
  ((SELECT id FROM orders WHERE order_number = 'BK-099950'), 11, 'Orbit of Glass', 15.50, 1);

-- Gift points redeemed on the older seed order.
INSERT INTO points_transactions (user_id, order_id, points, reason)
SELECT o.user_id, o.id, -o.points_used, 'REDEEMED' FROM orders o WHERE o.points_used > 0;
