# Vistula Marketplace – Cross-Application REST API Integration

**Team Project – IT · Vistula University**

| | |
|---|---|
| **Student** | Murat Açıkgöz – student ID **79865** |
| **Partner** | Ozan Zaloğlu – student ID **79789** |
| **My deployed application** | MY_APP_URL |
| **Partner's deployed application** | PARTNER_APP_URL |
| **Partner's GitHub repository** | PARTNER_REPO_URL |

## Description

An online marketplace that sells **its own products** and also shows **products of an external supplier**.

- *Our products* are stored in this application's own database and can be created, read, updated and deleted (CRUD) in the web interface or through the REST API.
- *External supplier products* come from my partner's application. My **backend** calls the partner's REST API (`GET /api/products`) and passes the result to the web interface. It never accesses the partner's database.
- The integration works in both directions: the partner's application calls my `GET /api/products` in the same way.
- If the partner API is slow or down, the request times out (5 s by default) and the page shows *"External supplier is temporarily unavailable"*. Our own products keep working.

**Technology:** Java 17, Spring Boot 3 (Web, Data JPA, Validation), H2 or PostgreSQL, HTML/CSS/JavaScript, Docker, Render.

## Architecture

```mermaid
flowchart LR
    U1([Browser]) -->|HTML + fetch| A
    U2([Browser]) -->|HTML + fetch| B
    subgraph A_sys [My application – 79865]
        A[Spring Boot backend<br/>/api/products<br/>/api/external-products]
        ADB[(Own database<br/>products)]
        A <-->|JPA| ADB
    end
    subgraph B_sys [Partner application – 79789]
        B[Partner backend<br/>/api/products]
        BDB[(Partner database<br/>products)]
        B <-->|own data access| BDB
    end
    A -->|REST: GET /api/products<br/>timeout + fallback| B
    B -->|REST: GET /api/products| A
```

```
 Browser ──► My app (Spring Boot) ──REST GET /api/products──► Partner app ──► Partner DB
                 │  ▲                                              │
                 ▼  │                                              │
             My own DB  ◄──────────REST GET /api/products──────────┘
```

Neither application reads the other one's database. All communication goes through the REST APIs.

## Shared API contract (agreed JSON format)

```json
{
  "id": 1,
  "name": "Laptop Pro 15",
  "description": "15-inch laptop, 16 GB RAM, 512 GB SSD",
  "price": 4299.00,
  "currency": "PLN",
  "category": "Electronics"
}
```

## REST API documentation

Base URL: `MY_APP_URL`

| Method | Endpoint | Description | Responses |
|---|---|---|---|
| GET | `/api/products` | All own products (optional `?category=Books`) | 200 |
| GET | `/api/products/{id}` | One own product | 200, 404 |
| POST | `/api/products` | Create a product | 201 (+ `Location`), 400 |
| PUT | `/api/products/{id}` | Update a product | 200, 400, 404 |
| DELETE | `/api/products/{id}` | Delete a product | 204, 404 |
| GET | `/api/external-products` | Products of the external supplier (partner API, called by my backend) | 200 |
| GET | `/api/external-products/{id}` | One product of the external supplier | 200, 404 |
| GET | `/api/info` | Student IDs, application name, version, partner API URL | 200 |

### Examples

**Get all products**

```bash
curl MY_APP_URL/api/products
```

```json
[
  { "id": 1, "name": "Laptop Pro 15", "description": "15-inch laptop, 16 GB RAM, 512 GB SSD", "price": 4299.00, "currency": "PLN", "category": "Electronics" },
  { "id": 2, "name": "Wireless Mouse", "description": "Ergonomic Bluetooth mouse", "price": 89.99, "currency": "PLN", "category": "Electronics" }
]
```

**Create a product**

```bash
curl -X POST MY_APP_URL/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Desk lamp","description":"LED, 3 colour modes","price":129.00,"currency":"PLN","category":"Home"}'
```

```json
{ "id": 6, "name": "Desk lamp", "description": "LED, 3 colour modes", "price": 129.00, "currency": "PLN", "category": "Home" }
```

**Update / delete**

```bash
curl -X PUT MY_APP_URL/api/products/6 -H "Content-Type: application/json" \
  -d '{"name":"Desk lamp","description":"LED, 5 colour modes","price":139.00,"currency":"PLN","category":"Home"}'
curl -X DELETE MY_APP_URL/api/products/6          # 204 No Content
```

**Validation error (400)**

```json
{ "timestamp": "2026-12-27T21:00:00Z", "status": 400, "error": "Bad Request",
  "message": "Validation failed", "errors": { "name": "must not be blank" } }
```

**External supplier products – partner available**

```bash
curl MY_APP_URL/api/external-products
```

```json
{
  "available": true,
  "source": "PARTNER_APP_URL/api/products",
  "message": "OK",
  "fetchedAt": "2026-12-27T21:00:00Z",
  "products": [
    { "id": 1, "name": "...", "description": "...", "price": 10.00, "currency": "PLN", "category": "..." }
  ]
}
```

**External supplier products – partner unavailable** (still HTTP 200, local data unaffected)

```json
{
  "available": false,
  "source": "PARTNER_APP_URL/api/products",
  "message": "External supplier is temporarily unavailable. Please try again later.",
  "fetchedAt": "2026-12-27T21:00:00Z",
  "products": []
}
```

## Configuration

| Environment variable | Meaning | Default |
|---|---|---|
| `PARTNER_API_URL` | Partner REST API, e.g. `https://partner.onrender.com/api/products` (the base URL also works) | – |
| `PARTNER_TIMEOUT_MS` | Timeout for calls to the partner API | `5000` |
| `JDBC_DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD` | Optional PostgreSQL database | H2 file database `./data/products` |
| `PORT` | HTTP port | `8080` |

## Running locally

Requirements: Java 17+ and Maven (or Docker).

```bash
git clone https://github.com/murat79865/vistula-marketplace-rest-integration.git
cd vistula-marketplace-rest-integration

# optional: point to the partner API
export PARTNER_API_URL=PARTNER_APP_URL/api/products

mvn spring-boot:run          # http://localhost:8080
mvn test                     # automated tests (CRUD, validation, partner unavailable, info)
```

With Docker:

```bash
docker build -t marketplace .
docker run -p 8080:8080 -e PARTNER_API_URL=PARTNER_APP_URL/api/products marketplace
```

## Deployment

Deployed on **Render** (free web service, Docker runtime) from this repository (`render.yaml`). `PARTNER_API_URL` is set in the Render environment settings.

Note: a free Render service sleeps after inactivity, so the first request can take up to a minute.

## Screenshots

| Screenshot | Shows |
|---|---|
| ![app](doc/01-app-local-and-external.png) | Web interface: *Our products* (own database) and *External supplier products* (partner API) |
| ![api](doc/02-api-products.png) | `GET /api/products` – JSON from my API |
| ![ext](doc/03-api-external-products.png) | `GET /api/external-products` – data retrieved from the partner API |
| ![down](doc/04-partner-unavailable.png) | Partner API unavailable – own products keep working |
