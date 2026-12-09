# Pharmacy Prices API

A REST API that compares the prices of common medicines in Bulgarian pharmacies.

It answers questions like:

- How much does Benalgin cost in each pharmacy, and where is it cheapest?
- Which pharmacies sell it in my city, and which of their stores are open right now?
- Which other medicines contain the same active ingredient?

The API is backend-only: it returns JSON and has no web pages. Every endpoint except register and login needs a
JWT token. Users can also keep a personal list of favourite medicines.

**What's inside**

- 10 common medicines (Aspirin, Benalgin, Analgin, Paracetamol, Nurofen Forte, No-Spa, Strepsils, Coldrex…), each a specific pack
- 168 prices from 36 pharmacies
- 462 physical stores in 77 cities, with addresses, phone numbers, coordinates and opening hours
- 11 active ingredients
- Data source: a scrape of aptechko.bg from **August 2024**; prices are in BGN and are not live

**Tech stack**: Java 25 · Spring Boot 4.2 · Spring Data JPA / Hibernate · SQLite · Spring Security with JWT (HS256) · Maven

---

## Requirements

| Needed | Notes |
|---|---|
| **JDK 25** | Check with `java -version` |
| Maven | **Not needed.** The project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads the right Maven version on first use |
| Postman | Optional, to try the API (see [Postman collection](#postman-collection)) |
| `sqlite3` or DB Browser for SQLite | Optional, to look inside the database |

No database server is needed: SQLite keeps everything in one file.

All commands below run from the project folder (`pharmacy-prices/`). On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Build

```bash
./mvnw package
```

This compiles the code, runs all tests and creates **`target/pharmacy-prices-0.0.1-SNAPSHOT.jar`**. That single
file contains the whole application, including all libraries and an embedded web server.

| Command | What it does |
|---|---|
| `./mvnw package` | Compile, test and build the jar |
| `./mvnw package -DskipTests` | Build the jar without running the tests (faster) |
| `./mvnw test` | Run only the tests |
| `./mvnw clean` | Delete the `target/` folder with all build output |

The first build downloads Maven and the libraries, which takes a few minutes. Later builds are fast.

## Run

First set **`JWT_SECRET`**, the key that signs login tokens. It must be at least 32 characters long. There is no
default, so the app refuses to start without it. For example, to create a random secret for the current terminal:

```bash
export JWT_SECRET="$(openssl rand -base64 48)"
```

To keep the same secret for every new terminal, add an `export JWT_SECRET='...'` line to `~/.bashrc`. Tokens signed
with an old secret stop working when the secret changes; log in again to get a new one. When starting the app from
IntelliJ, set the variable in *Run → Edit Configurations → Environment variables*.

Then either start the app directly from the source code:

```bash
./mvnw spring-boot:run
```

or run the jar you built:

```bash
java -jar target/pharmacy-prices-0.0.1-SNAPSHOT.jar
```

The API starts on **http://localhost:8080**. Stop it with `Ctrl+C`.

If `JWT_SECRET` is missing or too short, the app stops right away with this message:

```
APPLICATION FAILED TO START
...
    Property: app.jwt.secret
    Reason: is missing or too short. Set the JWT_SECRET environment variable to at least 32 characters
```

The tests set their own secret, so `./mvnw package` and `./mvnw test` work without `JWT_SECRET`.

To check that it works, call any endpoint without a token. It should answer `401`:

```bash
curl -i http://localhost:8080/api/medicines
```

### The database

On the first start the app creates **`pharmacy.db`** in the folder you started it from. It creates the tables from
`src/main/resources/schema.sql` and fills them from `src/main/resources/data.sql`. On later starts, existing tables
and rows are left alone, so registered users and favourites are kept.

To start over with a clean database, stop the app and delete `pharmacy.db`. Do this also after changing
`schema.sql` or `data.sql`. Note that it deletes all users.

### Configuration

Defaults are in `src/main/resources/application.properties`. Override them with environment variables or command-line options:

| Setting | Default | Change it with |
|---|---|---|
| JWT signing secret | none, **required** | `JWT_SECRET=<at least 32 characters>` |
| Port | `8080` | `SERVER_PORT=9090` or `--server.port=9090` |
| Token lifetime | `1h` | `APP_JWT_EXPIRATION=30m` |
| Database file | `pharmacy.db` in the current folder | `SPRING_DATASOURCE_URL='jdbc:sqlite:/path/to/file.db?foreign_keys=on'` |

Example:

```bash
JWT_SECRET='my-long-random-secret-at-least-32-chars' java -jar target/pharmacy-prices-0.0.1-SNAPSHOT.jar --server.port=9090
```

## How authentication works

1. **Register** (`POST /api/auth/register`) or **log in** (`POST /api/auth/login`) with a username and password.
   The answer contains a `token`.
2. Send that token with every other request, in this header:
   ```
   Authorization: Bearer <token>
   ```
3. The token is valid for 1 hour. After that, log in again.

Requests without a valid token get `401 Unauthorized`. Passwords are stored as BCrypt hashes, never as plain text.

## Postman collection

**`postman/pharmacy-prices.postman_collection.json`** contains all 28 requests, grouped in folders, each with a short
description and tests.

**Import it**

1. Open Postman → **Import** → choose the file `postman/pharmacy-prices.postman_collection.json`.
2. Start the API (see [Run](#run)).

**Use it**

1. Open **Auth → Register** and click **Send**. This creates a new user and **saves the token automatically**.
2. Every other request now works: the collection sends the saved token in the `Authorization` header for you.
3. When the token expires after 1 hour, send **Auth → Login** to get a new one.

**Collection variables** (click the collection → **Variables** tab) let you change what the requests ask for:

| Variable | Default | Meaning |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Where the API runs; change it if you use another port |
| `token` | *(empty)* | Filled in by Register and Login |
| `username` / `password` | *(random)* / `demo-password` | Register picks a new random username each time; Login reuses it |
| `medicineId` | `4` | Benalgin |
| `ingredientId` | `3` | metamizole sodium |
| `pharmacyId` | `64` | sopharmacy |
| `cityId` | `1451` | Sofia |
| `storeId` | `11265` | A store in Lyaskovets |

**Folders**

| Folder | Requests |
|---|---|
| Auth | Register, Login, wrong password (401), invalid input (400) |
| Medicines | List, search (`аспирин`), one medicine, prices, prices in a city, alternatives, not found (404) |
| Ingredients | List, medicines with an ingredient |
| Pharmacies | List, one pharmacy, its prices, its stores |
| Cities & stores | Cities, stores in a city, stores open now, store search, one store with opening hours |
| Favourites | Add, list, remove |
| Errors | No token (401), invalid token (401), unknown city (404) |

**Run everything at once:** right-click the collection → **Run collection** → **Run**. All tests should pass.
From the command line, the same works with Postman's runner
[Newman](https://www.npmjs.com/package/newman): `npx newman run postman/pharmacy-prices.postman_collection.json`.

## Endpoints

All paths start with `http://localhost:8080`. Everything except `/api/auth/**` needs the token.

### Auth

| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Body `{"username": "...", "password": "..."}`. Creates a user and returns a token (201). Username: 3–50 letters, digits, `.`, `_` or `-`. Password: at least 8 characters |
| POST | `/api/auth/login` | Body `{"username": "...", "password": "..."}`. Returns a token |

### Medicines and prices

| Method | Path | Description |
|---|---|---|
| GET | `/api/medicines?search=` | Medicines with lowest/highest price and number of pharmacies. `search` (optional) matches English or Bulgarian names |
| GET | `/api/medicines/{id}` | One medicine with its ingredients |
| GET | `/api/medicines/{id}/prices?cityId=` | Its price in every pharmacy, cheapest first. With `cityId`, only pharmacies that have a store in that city |
| GET | `/api/medicines/{id}/alternatives` | Other medicines sharing an active ingredient, with the shared ingredients listed. Strength differs, so this is not medical advice |
| GET | `/api/ingredients` | All active ingredients |
| GET | `/api/ingredients/{id}/medicines` | Medicines containing that ingredient |
| GET | `/api/pharmacies` | All pharmacies |
| GET | `/api/pharmacies/{id}` | One pharmacy |
| GET | `/api/pharmacies/{id}/prices` | Every tracked medicine in that pharmacy, with prices |

### Cities and stores

| Method | Path | Description |
|---|---|---|
| GET | `/api/cities` | Cities with their number of stores, biggest first |
| GET | `/api/cities/{id}/stores?openNow=` | Stores in a city |
| GET | `/api/pharmacies/{id}/stores?cityId=&openNow=` | Stores of one pharmacy chain |
| GET | `/api/stores?cityId=&pharmacyId=&openNow=` | Stores, with optional filters |
| GET | `/api/stores/{id}` | One store: address, phone, coordinates and weekly opening hours |

`openNow=true` keeps only stores open at this moment, in Bulgarian time. Every store in a response has an `openNow`
flag. In `hours`, `open24Hours` is `true` for stores open around the clock.

### Favourites

These always work on the logged-in user's own list; the server knows who you are from the token.

| Method | Path | Description |
|---|---|---|
| GET | `/api/me/favorites` | Your favourite medicines with their lowest price |
| POST | `/api/me/favorites/{medicineId}` | Add a favourite (204). Adding it twice is fine |
| DELETE | `/api/me/favorites/{medicineId}` | Remove a favourite (204) |

### Errors

Most errors come back as JSON in the standard problem-detail format:

```json
{"status": 404, "title": "Not Found", "detail": "Medicine 99 not found"}
```

| Status | When |
|---|---|
| 400 | Invalid input, e.g. a too short password. The body says only `"Invalid request content."` and doesn't name the field |
| 401 | Wrong username or password at login (JSON body as above) |
| 401 | Missing, invalid or expired token. The body is empty; the reason is in the `WWW-Authenticate` response header |
| 404 | The medicine, pharmacy, city, store or ingredient doesn't exist |
| 409 | The username is already taken |

### Example with curl

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"demo","password":"demo-password"}' | jq -r .token)

curl -s http://localhost:8080/api/medicines/4/prices -H "Authorization: Bearer $TOKEN" | jq
```

`jq` only pretty-prints the JSON and can be left out. If `demo` is already registered, use `/api/auth/login` with the same body.

## Database

10 tables in SQLite, created by `src/main/resources/schema.sql`.

### Relation diagram

GitHub, GitLab and IntelliJ's Markdown preview draw this as a picture. In IntelliJ, turn it on under
*Settings → Languages & Frameworks → Markdown → Mermaid*. Other viewers show the text; the short version below it
is easier to read there.

```mermaid
erDiagram
    pharmacy   ||--o{ price               : "lists"
    medicine   ||--o{ price               : "is priced in"
    pharmacy   ||--o{ store               : "owns"
    city       ||--o{ store               : "contains"
    store      ||--o{ working_hours       : "is open on"
    medicine   ||--o{ medicine_ingredient : "contains"
    ingredient ||--o{ medicine_ingredient : "is used in"
    app_user   ||--o{ favorite            : "saves"
    medicine   ||--o{ favorite            : "is saved in"

    pharmacy {
        INTEGER id PK
        TEXT name
        TEXT name_bg
        TEXT website
    }
    medicine {
        INTEGER id PK
        TEXT name
        TEXT name_bg
        TEXT strength
        TEXT form
        INTEGER pack_size
        TEXT manufacturer
    }
    ingredient {
        INTEGER id PK
        TEXT name UK
        TEXT name_bg
    }
    medicine_ingredient {
        INTEGER medicine_id PK, FK
        INTEGER ingredient_id PK, FK
    }
    price {
        INTEGER id PK
        INTEGER pharmacy_id FK "unique together with medicine_id"
        INTEGER medicine_id FK
        NUMERIC price
        NUMERIC old_price
        TEXT currency "BGN"
        BOOLEAN available
        TEXT listing_name
        TEXT product_url
        TEXT scraped_at
    }
    city {
        INTEGER id PK
        TEXT name
        TEXT name_bg
    }
    store {
        INTEGER id PK
        INTEGER pharmacy_id FK
        INTEGER city_id FK
        TEXT address
        TEXT phone
        REAL latitude
        REAL longitude
    }
    working_hours {
        INTEGER id PK
        INTEGER store_id FK "unique together with day_of_week"
        INTEGER day_of_week "1 = Monday ... 7 = Sunday"
        TEXT opens_at "HH:mm"
        TEXT closes_at "HH:mm"
    }
    app_user {
        INTEGER id PK
        TEXT username UK
        TEXT password_hash "BCrypt"
        TEXT created_at
    }
    favorite {
        INTEGER user_id PK, FK
        INTEGER medicine_id PK, FK
    }
```

How to read it:

- Each box is a table. **PK** is the primary key, **FK** a foreign key (it holds the `id` of a row in another table), **UK** a unique column.
- A `||--o{` line is a **one-to-many** relation: one row on the `||` side, zero or more rows on the `o{` side.
  For example, one pharmacy has many prices, and each price belongs to exactly one pharmacy.
- A **many-to-many** relation needs a join table in between, so it is drawn as two one-to-many lines:
  - medicine ↔ ingredient, through `medicine_ingredient`;
  - app_user ↔ medicine, through `favorite`.

  A join table's primary key is the pair of its two foreign keys, so the same pair can't be stored twice.

The same in short (`1 ──<` means one-to-many, `>──<` many-to-many):

```
ingredient >──< medicine          (join table: medicine_ingredient)
app_user   >──< medicine          (join table: favorite)

pharmacy 1 ──< price >── 1 medicine
pharmacy 1 ──< store >── 1 city
store    1 ──< working_hours
```

### Tables

| Table | What it holds | Java class |
|---|---|---|
| `pharmacy` | Pharmacy chains / online shops | `catalog/Pharmacy` |
| `medicine` | The tracked medicines, each a specific pack | `catalog/Medicine` |
| `price` | The price of one medicine in one pharmacy | `catalog/Price` |
| `ingredient` | Active substances | `catalog/Ingredient` |
| `medicine_ingredient` | Which medicine contains which ingredient | none: the `@ManyToMany` field `Medicine.ingredients` |
| `city` | Cities that have stores | `stores/City` |
| `store` | Physical stores: address, phone, coordinates | `stores/Store` |
| `working_hours` | Opening hours, one row per store and weekday (1 = Monday … 7 = Sunday) | `stores/WorkingHours` |
| `app_user` | Users who can log in | `auth/AppUser` |
| `favorite` | Each user's favourite medicines | none: the `@ManyToMany` field `AppUser.favorites` |

## Project structure

```
pharmacy-prices/
├── pom.xml                         project setup and libraries (Maven)
├── mvnw, mvnw.cmd                  Maven Wrapper
├── QUESTIONS.md                    likely questions about the project, with short answers
├── postman/                        Postman collection
├── tools/extract_from_dump.py      builds data.sql from the original database dump
└── src/
    ├── main/java/bg/tu/pharmacy/
    │   ├── PharmacyPricesApplication.java   entry point (main method)
    │   ├── auth/        users, register and login, token creation
    │   ├── catalog/     medicines, ingredients, pharmacies, prices
    │   ├── stores/      cities, stores, opening hours
    │   ├── favorites/   users' favourite medicines
    │   ├── config/      security/JWT setup, clock, date converters for SQLite
    │   └── web/         error responses
    ├── main/resources/
    │   ├── application.properties   settings
    │   ├── schema.sql               table definitions
    │   └── data.sql                 seed data
    └── test/                        automated tests
```

Each feature folder follows the usual Spring layers: **controller** (HTTP endpoints) → **service** (logic) →
**repository** (database access). **Entities** map to tables, and **DTOs** define the JSON responses.

## Where the data comes from

`src/main/resources/data.sql` is generated from `../db_dump.sql`, a 1 GB MariaDB dump of aptechko.bg (August 2024),
by `tools/extract_from_dump.py`:

- **Pharmacies, cities, stores and opening hours** are copied from the dump.
- **Prices**: each pharmacy names its products differently, and the dump doesn't link them to its medicine table.
  So the script matches the product titles by brand name, rejects other variants (e.g. Benalgin *Rapid*, Nurofen
  *Femina*), and requires the exact pack size (e.g. 20 tablets). Listings without a pack size in the title are skipped,
  so some pharmacies are missing for some medicines.
- **Medicines and ingredients** are defined by hand at the top of the script; the dump has no ingredient data.

To regenerate the data (about 1 minute):

```bash
python3 tools/extract_from_dump.py ../db_dump.sql tools/out
cp tools/out/data.sql src/main/resources/data.sql
rm -f pharmacy.db
```

To track another medicine, add it to `PRODUCTS` in the script and regenerate.
