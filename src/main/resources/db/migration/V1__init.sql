-- Turaco Market: accounts, stores, seller agreements and the catalogue.
-- Never edit this file once it has run anywhere: add V2__..., V3__... instead.
-- Money is held in whole cents. Prices stored here are the SELLER's prices; the
-- platform fee is added when they are read.

-- identity ---------------------------------------------------------------
CREATE TABLE app_user (
    id            uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    auth_subject  text        NOT NULL UNIQUE,          -- Keycloak "sub" claim
    email         text        NOT NULL UNIQUE,
    display_name  text,
    role          text        NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    disabled_at   timestamptz
);

-- stores -----------------------------------------------------------------
CREATE TABLE seller_agreement (
    id             uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        uuid        NOT NULL REFERENCES app_user (id),
    terms_version  text        NOT NULL,
    accepted_terms text        NOT NULL,                -- the settings in force when accepted
    agreed_at      timestamptz NOT NULL,
    UNIQUE (user_id, terms_version)
);

CREATE TABLE store (
    id                       uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id                 uuid        NOT NULL UNIQUE REFERENCES app_user (id),
    slug                     text        NOT NULL UNIQUE CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    name                     text        NOT NULL,
    tagline                  text        NOT NULL DEFAULT '',
    status                   text        NOT NULL DEFAULT 'PENDING'
                             CHECK (status IN ('PENDING', 'ACTIVE', 'SUSPENDED')),
    primary_colour           text        NOT NULL,
    secondary_colour         text        NOT NULL,
    tertiary_colour          text        NOT NULL,
    heading_font             text        NOT NULL,
    body_font                text        NOT NULL,
    heading_size             smallint    NOT NULL CHECK (heading_size BETWEEN 28 AND 56),
    body_size                smallint    NOT NULL CHECK (body_size BETWEEN 14 AND 20),
    collection_street        text        NOT NULL,
    collection_suburb        text        NOT NULL,
    collection_city          text        NOT NULL,
    collection_postal_code   text        NOT NULL,
    contact_name             text        NOT NULL,
    contact_mobile           text        NOT NULL,
    contact_email            text        NOT NULL,
    free_delivery_over_cents bigint      CHECK (free_delivery_over_cents > 0),
    food_certificate_status  text        NOT NULL DEFAULT 'NONE'
                             CHECK (food_certificate_status IN ('NONE', 'PENDING', 'VERIFIED', 'REJECTED')),
    food_certificate_number  text,
    food_municipality        text,
    food_confirmed_by        text,                      -- the municipal official who confirmed it
    food_confirmed_on        date,
    created_at               timestamptz NOT NULL DEFAULT now(),
    updated_at               timestamptz NOT NULL DEFAULT now(),
    CHECK (food_certificate_status <> 'VERIFIED'
           OR (food_confirmed_by IS NOT NULL AND food_confirmed_on IS NOT NULL))
);

-- catalog ----------------------------------------------------------------
CREATE TABLE category (
    id        uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    store_id  uuid NOT NULL REFERENCES store (id) ON DELETE CASCADE,
    parent_id uuid,
    slug      text NOT NULL,
    name      text NOT NULL,
    position  int  NOT NULL,
    UNIQUE (id, store_id),
    -- A subcategory must belong to the same store as its parent.
    FOREIGN KEY (parent_id, store_id) REFERENCES category (id, store_id) ON DELETE CASCADE
);
CREATE UNIQUE INDEX category_top_slug ON category (store_id, slug) WHERE parent_id IS NULL;
CREATE UNIQUE INDEX category_sub_slug ON category (parent_id, slug) WHERE parent_id IS NOT NULL;

CREATE TABLE product (
    id                  uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    store_id            uuid         NOT NULL REFERENCES store (id) ON DELETE CASCADE,
    category_id         uuid         NOT NULL,
    slug                text         NOT NULL,
    name                text         NOT NULL,
    description         text         NOT NULL,
    in_the_box          text         NOT NULL,
    ingredients         text,
    option_name         text,
    price_cents         bigint       NOT NULL CHECK (price_cents > 0),
    special_price_cents bigint       CHECK (special_price_cents > 0 AND special_price_cents < price_cents),
    special_ends_on     date,
    stock               int          NOT NULL CHECK (stock >= 0),
    length_cm           numeric(6,1) NOT NULL CHECK (length_cm > 0),
    width_cm            numeric(6,1) NOT NULL CHECK (width_cm > 0),
    height_cm           numeric(6,1) NOT NULL CHECK (height_cm > 0),
    weight_kg           numeric(7,3) NOT NULL CHECK (weight_kg > 0),
    food                boolean      NOT NULL,
    published           boolean      NOT NULL DEFAULT false,
    created_at          timestamptz  NOT NULL DEFAULT now(),
    updated_at          timestamptz  NOT NULL DEFAULT now(),
    UNIQUE (store_id, slug),
    FOREIGN KEY (category_id, store_id) REFERENCES category (id, store_id),
    CHECK ((special_price_cents IS NULL) = (special_ends_on IS NULL))
);
CREATE INDEX product_by_category ON product (category_id) WHERE published;

CREATE TABLE product_option (
    product_id          uuid   NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    position            int    NOT NULL,
    label               text   NOT NULL,
    price_cents         bigint NOT NULL CHECK (price_cents > 0),
    special_price_cents bigint CHECK (special_price_cents > 0 AND special_price_cents < price_cents),
    PRIMARY KEY (product_id, position)
);
