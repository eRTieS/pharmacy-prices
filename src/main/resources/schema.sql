-- Runs on every start; IF NOT EXISTS keeps existing data (e.g. registered users).
-- After changing a table here, delete pharmacy.db so it is recreated.

CREATE TABLE IF NOT EXISTS pharmacy (
    id       INTEGER PRIMARY KEY,
    name     TEXT NOT NULL,
    name_bg  TEXT NOT NULL,
    website  TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS medicine (
    id           INTEGER PRIMARY KEY,
    name         TEXT    NOT NULL,
    name_bg      TEXT    NOT NULL,
    strength     TEXT    NOT NULL,
    form         TEXT    NOT NULL,
    pack_size    INTEGER NOT NULL,
    manufacturer TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS ingredient (
    id      INTEGER PRIMARY KEY,
    name    TEXT NOT NULL UNIQUE,
    name_bg TEXT NOT NULL
);

-- many-to-many: a medicine has several ingredients, an ingredient is in several medicines
CREATE TABLE IF NOT EXISTS medicine_ingredient (
    medicine_id   INTEGER NOT NULL REFERENCES medicine (id),
    ingredient_id INTEGER NOT NULL REFERENCES ingredient (id),
    PRIMARY KEY (medicine_id, ingredient_id)
);

-- One row per (pharmacy, medicine): the price of that medicine in that pharmacy.
CREATE TABLE IF NOT EXISTS price (
    id           INTEGER PRIMARY KEY,
    pharmacy_id  INTEGER        NOT NULL REFERENCES pharmacy (id),
    medicine_id  INTEGER        NOT NULL REFERENCES medicine (id),
    price        NUMERIC(10, 2) NOT NULL,
    old_price    NUMERIC(10, 2),
    currency     TEXT           NOT NULL DEFAULT 'BGN',
    available    BOOLEAN        NOT NULL DEFAULT 1,
    listing_name TEXT           NOT NULL,
    product_url  TEXT           NOT NULL,
    scraped_at   TEXT           NOT NULL,
    UNIQUE (pharmacy_id, medicine_id)
);

CREATE INDEX IF NOT EXISTS idx_price_medicine ON price (medicine_id);

CREATE TABLE IF NOT EXISTS city (
    id      INTEGER PRIMARY KEY,
    name    TEXT NOT NULL,
    name_bg TEXT NOT NULL
);

-- A physical shop of a pharmacy chain, in one city.
CREATE TABLE IF NOT EXISTS store (
    id          INTEGER PRIMARY KEY,
    pharmacy_id INTEGER NOT NULL REFERENCES pharmacy (id),
    city_id     INTEGER NOT NULL REFERENCES city (id),
    address     TEXT    NOT NULL,
    phone       TEXT,
    latitude    REAL    NOT NULL,
    longitude   REAL    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_store_city ON store (city_id);
CREATE INDEX IF NOT EXISTS idx_store_pharmacy ON store (pharmacy_id);

-- Opening hours of a store, one row per weekday (1 = Monday ... 7 = Sunday).
-- opens_at = closes_at = '00:00' means open 24 hours.
CREATE TABLE IF NOT EXISTS working_hours (
    id          INTEGER PRIMARY KEY,
    store_id    INTEGER NOT NULL REFERENCES store (id),
    day_of_week INTEGER NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    opens_at    TEXT    NOT NULL,
    closes_at   TEXT    NOT NULL,
    UNIQUE (store_id, day_of_week)
);

CREATE TABLE IF NOT EXISTS app_user (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    created_at    TEXT NOT NULL
);

-- many-to-many: the medicines a user saved as favourites
CREATE TABLE IF NOT EXISTS favorite (
    user_id     INTEGER NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    medicine_id INTEGER NOT NULL REFERENCES medicine (id),
    PRIMARY KEY (user_id, medicine_id)
);
