# turaco-api

Turaco Market: the backend API.

Java 25, Spring Boot 4.1, PostgreSQL, Keycloak.

## Run locally

1. Start the services: `docker compose up -d`
2. Run `TuracoApplication` in IntelliJ, or `.\mvnw.cmd spring-boot:run`
3. Check http://localhost:8090/actuator/health returns `"status":"UP"`

| Service    | Address               | Development login     |
|------------|-----------------------|-----------------------|
| API        | http://localhost:8090 |                       |
| PostgreSQL | localhost:5442        | turaco / devpassword  |
| Keycloak   | http://localhost:8190 | admin / admin         |
| Mailpit    | http://localhost:8035 |                       |

API docs (Swagger UI): http://localhost:8090/swagger-ui.html

The passwords and the `turaco-web` client secret here are for local development only.

## Settings

Fee bands (`turaco.commission`) and business rules (`turaco.rules`) are in
`src/main/resources/application.yaml`. Undecided rules are listed in a warning at startup.
`GET /api/v1/settings` returns them, and the website reads them from there. After changing anything sellers agree to, raise
`terms-version`: sellers must accept it before they can change their store or products.

## Dummy data

The `local` profile loads 5 invented stores, 34 products and a few reviews from
`src/main/resources/db/seed`. To start with an empty database instead, remove that folder
from `spring.flyway.locations` before the first start. To clear data already loaded, delete
the `turaco_postgres_data` volume (this removes everything in the local database).

## Pictures

Products take up to 6 pictures and each store one logo: JPEG or PNG, up to 5 MB. Hidden
details such as GPS position are removed. Pictures are stored in the database for now.

## Sign-in

Keycloak creates the `turaco` realm from `keycloak/realm/turaco-realm.json` on its first
start. Changes to that file are not applied to an existing realm: delete the realm (or the
`turaco_keycloak_data` volume) and start again.

Users must confirm their email address. The emails appear in Mailpit.

### Try signed-in endpoints

The website handles this for you. To test the API by hand:

1. Register at http://localhost:8190/realms/turaco/account and confirm the email in Mailpit.
2. Get a token in PowerShell (it lasts 5 minutes):

```
$login = @{ grant_type = "password"; client_id = "turaco-dev"; username = "you@example.com"; password = "your-test-password" }
(Invoke-RestMethod -Method Post -Uri http://localhost:8190/realms/turaco/protocol/openid-connect/token -Body $login).access_token
```

3. In Swagger UI choose **Authorize** and paste the token.

The `turaco-dev` client takes a password directly. Never create it in production.

### Make an administrator

Call `GET /api/v1/me` once so the account exists, then:

```
docker compose exec postgres psql -U turaco -d turaco -c "UPDATE app_user SET role = 'ADMIN' WHERE email = 'you@example.com'"
```

## How selling works

1. `POST /api/v1/seller/agreement` accepts the current terms.
2. `POST /api/v1/seller/store` opens a store. It is `PENDING` and hidden.
3. An administrator checks the seller and sets the store `ACTIVE`.
4. Products show to buyers when published. Food products also need a verified certificate.

Sellers mark their own products as food, so check new listings for food that is not marked.

## Carts and orders

A cart and wishlist belong to an account. Cart prices are calculated each time they are
read; an order copies the names and prices in force when it was placed. One order holds a
parcel for each seller, with its own delivery fee (`turaco.delivery.flat-fee-rand`, free
above a seller's own minimum, in which case the seller pays it).

| Parcel status      | Reached when                                      |
|--------------------|---------------------------------------------------|
| `AWAITING_PAYMENT` | Checkout. Stock is reserved.                      |
| `TO_PACK`          | The order is paid                                 |
| `READY`            | The seller has packed it                          |
| `IN_TRANSIT`       | The courier collected it                          |
| `DELIVERED`        | The courier delivered it                          |
| `COMPLETED`        | The buyer confirmed, or the release days passed   |
| `DISPUTED`         | The buyer reported a problem: payment stays held  |
| `REFUNDED`         | An administrator settled a dispute for the buyer  |
| `CANCELLED`        | Not paid in time, or the seller could not send it |

**No money moves.** Payment is simulated, and only while
`turaco.orders.simulated-payments` is on, which only the `local` profile sets. With it off,
checkout is refused. Releases and refunds are records only. Courier updates are entered by
an administrator (`/api/v1/admin/parcels`).

An unpaid order is cancelled after `turaco.orders.unpaid-minutes` and its stock returned. A
job that runs every minute does this and releases due payments.

## Tests

`.\mvnw.cmd test`

## Modules

Each package under `za.co.turacomarket` is a module: `identity`, `stores`, `catalog`,
`shopping`, `orders`, `pricing`, `rules` and `shared`, plus `config` for wiring. A module may use another module's
top-level package only; put private code in an `internal` subpackage. `ModularityTests`
enforces this.

## Errors

Errors are returned as Problem Details (`application/problem+json`). Throw `ApiException`
from `shared` for expected failures.

## Database changes

Flyway applies the files in `src/main/resources/db/migration` at startup.
Add a new numbered file for every change; never edit one that has already run.

## Not built yet

Real payments, payouts and refunds, The Courier Guy, emails about orders, identity and bank
checks, certificate file uploads, writing reviews, and account deletion or data export.
Before real payments, also block sellers from buying from their own store.
