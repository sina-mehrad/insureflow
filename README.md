
# InsureFlow

InsureFlow is a backend platform for vehicle insurance
quotation, offer comparison, and policy issuance.

It demonstrates how an insurance marketplace can manage
the customer journey from authentication to policy purchase
using a modular, maintainable, and secure architecture.

## Features

- Customer registration and authentication
- JWT-based authentication and authorization
- Insurance company and product catalog
- Vehicle insurance quotation generation
- Dynamic premium calculation
- Insurance offer comparison
- Time-limited quotations
- Simulated payment processing
- Insurance policy issuance
- Customer policy history
- Duplicate policy issuance prevention
- Customer-level resource isolation
- REST API documentation using Swagger UI

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.2 | Application framework |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| Spring Data JPA | Persistence |
| PostgreSQL 17 | Relational database |
| Flyway | Database migrations |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Mockito | Unit testing |
| Docker | Application containerization |
| Docker Compose | Local infrastructure |
| OpenAPI / Swagger | API documentation |

## Architecture

InsureFlow follows a modular monolith architecture
combined with Hexagonal Architecture (Ports and Adapters).

The application is divided into four business modules:

| Module | Responsibility |
|---|---|
| Identity | Registration, authentication and identity management |
| Catalog | Insurance companies and available products |
| Quotation | Premium calculation and insurance offers |
| Policy | Payment simulation, policy issuance and retrieval |

Each business module separates its responsibilities into:

- Domain: business models, rules and invariants.
- Application: use cases, services and ports.
- Adapters: REST controllers, persistence and infrastructure.
- Configuration: dependency wiring.

### Architectural Decisions

A modular monolith was selected instead of microservices
to reduce operational complexity while maintaining clear
business boundaries.

Hexagonal Architecture keeps business logic independent
of infrastructure concerns and allows external dependencies
to be replaced without tightly coupling the domain to
specific technologies.

PostgreSQL provides transactional consistency, relational
integrity, and database-level enforcement of business
constraints.

Flyway provides version-controlled and repeatable
database migrations.

JWT provides stateless authentication for protected
REST endpoints.

## Getting Started

### Prerequisites

For Docker-based execution:

- Docker
- Docker Compose
- OpenSSL

### Run with Docker Compose

Clone the repository:

```bash
git clone https://github.com/sina-mehrad/insureflow.git
cd insureflow
```

Create a local environment file:

```bash
printf 'DB_PASSWORD=secret\nINSUREFLOW_JWT_SECRET=%s\n' \
  "$(openssl rand -base64 32)" > .env

chmod 600 .env
```

The environment file contains local configuration and
must not be committed to version control.

Build and start the application:

```bash
docker compose up --build -d
```

Check the running services:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

Access Swagger UI:

http://localhost:8080/docs

OpenAPI specification:

http://localhost:8080/v3/api-docs

Stop the application:

```bash
docker compose down
```

Database data is preserved using a Docker volume.

## Local Development

For execution outside Docker, the following are required:

- Java 25
- Docker and Docker Compose

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Configure environment variables:

```bash
export INSUREFLOW_JWT_SECRET="$(openssl rand -base64 32)"
export SPRING_DOCKER_COMPOSE_ENABLED=false
```

Start the application using the Maven Wrapper:

```bash
./mvnw spring-boot:run
```

The application runs on port 8080.
PostgreSQL is exposed locally on port 55433.

## REST API

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/v1/auth/register | Register a customer |
| POST | /api/v1/auth/login | Authenticate a customer |

### Insurance Catalog

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/catalog/companies | List insurance companies |
| GET | /api/v1/catalog/products | List available products |

### Quotations

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/v1/quotations | Generate insurance offers |
| GET | /api/v1/quotations/{id} | Retrieve a quotation |
| GET | /api/v1/quotations | List customer quotations |

### Policies

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/v1/quotations/{quotationId}/purchase | Purchase an insurance offer |
| GET | /api/v1/policies/{id} | Retrieve an issued policy |
| GET | /api/v1/policies | List customer policies |

All catalog, quotation, and policy endpoints require
a valid JWT access token.

## Example Customer Workflow

### 1. Register

POST /api/v1/auth/register

```json
{
  "email": "customer@example.com",
  "password": "InsureFlowExample@2026"
}
```

### 2. Authenticate

POST /api/v1/auth/login

Use the registered email and password to obtain an access
token.

Include the token in subsequent requests:

```http
Authorization: Bearer <access-token>
```

Alternatively, use the Authorize button in Swagger UI.

### 3. Generate a quotation

POST /api/v1/quotations

```json
{
  "vehicleType": "PASSENGER_CAR",
  "manufacturingYear": 2020,
  "noClaimDiscountPercentage": 20,
  "previousClaimsCount": 0
}
```

The response contains a quotation ID and available
insurance offers with calculated premiums and
coverage limits.

### 4. Purchase an insurance offer

POST /api/v1/quotations/{quotationId}/purchase

```json
{
  "offerId": "<selected-offer-id>"
}
```

Use the quotation ID and offer ID returned in the
previous step.

After simulated payment approval, the application
issues an insurance policy and returns HTTP 201 Created.

### 5. Retrieve the policy

GET /api/v1/policies/{id}

Use the policy ID returned by the purchase endpoint.

## Business Rules

- Insurance premiums are calculated based on the
  selected product, vehicle type, vehicle age,
  previous claims, and no-claim discount.
- Monetary amounts are represented using BigDecimal.
- Insurance amounts are expressed in Iranian rials (IRR).
- Generated quotations are valid for 30 minutes.
- Customers can purchase only offers belonging to
  their own valid quotations.
- Only one policy can be issued per quotation.
- Policy issuance requires payment approval.
- Issued policies provide one year of coverage.
- Customers can access only their own quotations
  and policies.

## Database Design

The database consists of six principal tables:

- users
- insurance_companies
- insurance_products
- quotations
- insurance_offers
- policies

Foreign keys, unique constraints, check constraints,
and indexes enforce data integrity and support
efficient data access.

A unique constraint on the policy quotation ID prevents
duplicate policy issuance, including competing
purchase requests at the database level.

Database schema changes and initial demonstration
catalog data are managed through Flyway migrations.

## Security

- BCrypt password hashing
- Signed JWT access tokens
- Stateless authentication
- Customer-level resource authorization
- Request validation
- Environment-based secret configuration
- Database-level integrity constraints
- Non-root application container execution

The local Docker configuration is intended for
development and demonstration rather than production.

## Testing

The project includes unit and integration tests covering:

- Authentication and registration
- Password hashing
- JWT generation
- Persistence mapping
- Premium calculation
- Policy number generation
- Payment simulation
- Policy issuance
- Customer ownership validation
- Duplicate issuance prevention

Start PostgreSQL before running the test suite:

```bash
docker compose up -d postgres
```

Run the tests and verify the build:

```bash
./mvnw clean verify
```

When all Maven dependencies are already cached locally,
offline verification is also supported:

```bash
./mvnw -o clean verify
```

## Scope and Limitations

InsureFlow is a demonstration backend application.

Insurance companies, products, pricing rules, and payment
processing are simulated. The application does not issue
real insurance contracts or process actual payments.

Production deployment would require additional security
hardening, regulatory validation, real provider
integrations, payment idempotency, and reconciliation
mechanisms.

## Future Improvements

- Real insurance-provider integration
- Payment gateway integration
- Payment idempotency and reconciliation
- Policy renewal and cancellation
- Claims management
- Distributed caching
- Enhanced observability
- Production-grade secret management

## Author

Sina Mehrad

Java Backend Developer

GitHub: https://github.com/sina-mehrad
