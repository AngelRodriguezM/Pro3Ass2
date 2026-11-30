# Slaughterhouse system – PRO3 course assignment

Two applications:

| Application | Folder | What it does |
|---|---|---|
| **Central server** | `/` (root) | Spring Boot. REST API for animals (Part 3), trays, parts, products and recall. gRPC traceability service (Part 2). Central PostgreSQL (Supabase) database. |
| **Station app** | `/station-app` | One Spring Boot app that runs as station 1, 2 or 3. Each station has its **own local H2 database** and forwards its registrations to the central server in the background. |

## Why the stations have their own database

The customer requires that *work doesn't stop at a station just because the network is down*.
So stations never call the central server while the operator waits. Instead (transactional outbox / store-and-forward):

1. The operator registers something at the station. It is saved in the station's local DB, **and** an outbox message is saved in the **same local transaction**.
2. A background job (`OutboxForwarder`, every 5 s) POSTs pending messages to the central server.
3. Delivery rules:
   - `2xx` or `409 Conflict` → delivered (409 means an earlier attempt got through, so retries are safe)
   - `404` → retried later (e.g. station 2 synced a part before station 1 synced the animal)
   - `400` → marked FAILED; a person must look at it (`GET /sync`)
   - server unreachable → retried later

Communication types: **operator → station** is direct (synchronous, local). **Station → central** is indirect (asynchronous, store-and-forward). **External portal → central** is direct (synchronous HTTPS). **gRPC clients → central** are direct (synchronous).

## Running

```bash
# central server (needs SUPABASE_DB_URL in .env)
./mvnw spring-boot:run

# stations, each in its own terminal
cd station-app
./mvnw spring-boot:run -Dspring-boot.run.profiles=station1   # port 8081, registration
./mvnw spring-boot:run -Dspring-boot.run.profiles=station2   # port 8082, cutting
./mvnw spring-boot:run -Dspring-boot.run.profiles=station3   # port 8083, packing
```

Set `station.central-url` if the central server is not on `http://localhost:8080`.

## Testing

```bash
./mvnw test                  # central server: services, gRPC, controller, full flow on H2
cd station-app && ./mvnw test   # stations: outbox rules, offline registration, HTTP client
```

`requests.http` contains a manual end-to-end walkthrough (station 1 → 2 → 3 → recall).

## Station endpoints

| Station | Endpoints |
|---|---|
| 1 – registration | `POST/GET /animals`, `GET /animals/{id}` |
| 2 – cutting | `POST/GET /trays`, `GET /trays/{id}`, `POST/GET /parts` |
| 3 – packing | `POST/GET /products` |
| all | `GET /sync` (what's not delivered yet), `POST /sync/now` |

## Central endpoints

| Endpoint | Used by |
|---|---|
| `POST /animals`, `GET /animals/{id}`, `/animals/date/{yyyy-MM-dd}`, `/animals/origin/{supplier}` | station 1, Part 3 |
| `POST /trays`, `GET /trays/{id}`, `POST /parts`, `GET /parts/{id}` | station 2 |
| `POST /products`, `GET /products/{id}` | station 3 |
| `GET /recall/animals/{id}`, `GET /recall/products/{id}/animals` | external portal |
| gRPC `TraceabilityService` (`GetAnimalsForProduct`, `GetProductsForAnimal`) | internal clients, Part 2 |
