-- V4: support for the orders API.

-- Public order numbers ("BK-100300", ...). Starts above the seeded demo orders (max BK-100231).
CREATE SEQUENCE order_number_seq START WITH 100300 INCREMENT BY 1;

-- Cancelling an order reverses the gift points it earned, so the ledger needs one more reason.
ALTER TABLE points_transactions DROP CONSTRAINT points_transactions_reason_check;
ALTER TABLE points_transactions ADD CONSTRAINT points_transactions_reason_check
    CHECK (reason IN ('OPENING_BALANCE', 'WELCOME_BONUS', 'REDEEMED', 'EARNED', 'REFUND', 'EARNED_REVERSAL'));
