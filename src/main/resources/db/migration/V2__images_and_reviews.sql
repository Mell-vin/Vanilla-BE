-- Product photos, store logos and product reviews.
-- Images live in the database for now; move them to object storage before they grow large.

CREATE TABLE product_image (
    id           uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id   uuid        NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    position     int         NOT NULL,
    content_type text        NOT NULL CHECK (content_type IN ('image/jpeg', 'image/png')),
    data         bytea       NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX product_image_by_product ON product_image (product_id, position);

CREATE TABLE store_logo (
    id           uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    store_id     uuid        NOT NULL UNIQUE REFERENCES store (id) ON DELETE CASCADE,
    content_type text        NOT NULL CHECK (content_type IN ('image/jpeg', 'image/png')),
    data         bytea       NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now()
);

-- Writing reviews waits for orders, so that only buyers can review.
CREATE TABLE review (
    id             uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id     uuid        NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    author_name    text        NOT NULL,
    rating         smallint    NOT NULL CHECK (rating BETWEEN 1 AND 5),
    body           text        NOT NULL,
    verified_buyer boolean     NOT NULL DEFAULT false,
    created_at     timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX review_by_product ON review (product_id, created_at DESC);
