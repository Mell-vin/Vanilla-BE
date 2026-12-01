-- Carts, wishlists, delivery addresses and orders.
-- Prices on a cart are never stored: they are calculated each time. An order copies
-- the prices and names in force when it was placed.

-- shopping ---------------------------------------------------------------
CREATE TABLE cart_item (
    id           uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      uuid        NOT NULL REFERENCES app_user (id),
    product_id   uuid        NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    option_label text        NOT NULL DEFAULT '',      -- empty when there is no choice
    quantity     int         NOT NULL CHECK (quantity BETWEEN 1 AND 99),
    added_at     timestamptz NOT NULL,
    UNIQUE (user_id, product_id, option_label)
);

CREATE TABLE wishlist_item (
    id           uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      uuid        NOT NULL REFERENCES app_user (id),
    product_id   uuid        NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    option_label text        NOT NULL DEFAULT '',
    added_at     timestamptz NOT NULL,
    UNIQUE (user_id, product_id, option_label)
);

-- orders -----------------------------------------------------------------
CREATE TABLE saved_address (
    user_id          uuid PRIMARY KEY REFERENCES app_user (id),
    recipient_name   text NOT NULL,
    recipient_mobile text NOT NULL,
    street           text NOT NULL,
    suburb           text NOT NULL,
    city             text NOT NULL,
    postal_code      text NOT NULL
);

CREATE SEQUENCE order_number START 1001;

CREATE TABLE customer_order (
    id                uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    number            text        NOT NULL UNIQUE,
    buyer_id          uuid        NOT NULL REFERENCES app_user (id),
    status            text        NOT NULL CHECK (status IN ('AWAITING_PAYMENT', 'PAID', 'CANCELLED')),
    recipient_name    text        NOT NULL,
    recipient_mobile  text        NOT NULL,
    street            text        NOT NULL,
    suburb            text        NOT NULL,
    city              text        NOT NULL,
    postal_code       text        NOT NULL,
    items_cents       bigint      NOT NULL CHECK (items_cents > 0),
    delivery_cents    bigint      NOT NULL CHECK (delivery_cents >= 0),
    placed_at         timestamptz NOT NULL,            -- the buyer accepted the terms then
    pay_by            timestamptz NOT NULL,
    paid_at           timestamptz,
    payment_reference text,
    version           bigint      NOT NULL,
    CHECK ((status = 'PAID') = (paid_at IS NOT NULL))
);
CREATE INDEX customer_order_by_buyer ON customer_order (buyer_id, placed_at DESC);
CREATE INDEX customer_order_unpaid ON customer_order (pay_by) WHERE status = 'AWAITING_PAYMENT';

-- One parcel for each seller in an order.
CREATE TABLE parcel (
    id                   uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id             uuid        NOT NULL REFERENCES customer_order (id),
    store_id             uuid        NOT NULL REFERENCES store (id),
    store_slug           text        NOT NULL,
    store_name           text        NOT NULL,
    position             int         NOT NULL,
    status               text        NOT NULL CHECK (status IN ('AWAITING_PAYMENT', 'TO_PACK', 'READY',
                             'IN_TRANSIT', 'DELIVERED', 'DISPUTED', 'COMPLETED', 'REFUNDED', 'CANCELLED')),
    items_cents          bigint      NOT NULL CHECK (items_cents > 0),          -- what the buyer pays
    delivery_cents       bigint      NOT NULL CHECK (delivery_cents >= 0),      -- paid by the buyer
    seller_items_cents   bigint      NOT NULL CHECK (seller_items_cents > 0),   -- the seller's prices
    seller_delivery_cents bigint     NOT NULL CHECK (seller_delivery_cents >= 0), -- free delivery offers
    ready_at             timestamptz,
    delivered_at         timestamptz,
    release_at           timestamptz,                  -- when payment releases by itself
    closed_at            timestamptz,
    problem              text,                         -- what the buyer reported
    note                 text,                         -- why it was cancelled, or how it was resolved
    version              bigint      NOT NULL,
    UNIQUE (order_id, position)
);
CREATE INDEX parcel_by_store ON parcel (store_id);
CREATE INDEX parcel_by_status ON parcel (status);

CREATE TABLE order_line (
    id                uuid   PRIMARY KEY DEFAULT gen_random_uuid(),
    parcel_id         uuid   NOT NULL REFERENCES parcel (id),
    position          int    NOT NULL,
    product_id        uuid   REFERENCES product (id) ON DELETE SET NULL,
    product_slug      text   NOT NULL,
    name              text   NOT NULL,
    category_slug     text   NOT NULL,
    option_label      text   NOT NULL,
    image_id          uuid,
    quantity          int    NOT NULL CHECK (quantity > 0),
    unit_cents        bigint NOT NULL CHECK (unit_cents > 0),
    seller_unit_cents bigint NOT NULL CHECK (seller_unit_cents > 0)
);
CREATE INDEX order_line_by_parcel ON order_line (parcel_id);
