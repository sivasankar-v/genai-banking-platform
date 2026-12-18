# Banking Platform API

A banking backend built with **Spring Boot 4**, **Spring Security**, **JWT authentication**, **PostgreSQL**, **Docker** and **OpenAPI (Swagger)**.

It covers core banking operations: customer management, accounts, deposits, withdrawals, transfers, beneficiaries and a loan approval workflow.

---

# Features

## Authentication and authorization
- User registration and login
- Stateless JWT authentication (custom filter, BCrypt password hashing)
- Role-based authorization: only users with the `ADMIN` role can approve or reject loans

## Customer management
- Create, update, get, search and delete customers

## Account management
- Open accounts
- Get an account by ID, account number or customer
- Freeze and close accounts

## Transactions
- Deposit, withdraw and transfer money, inside database transactions with balance checks
- Transaction history per account

## Beneficiaries
- Add, update and delete beneficiaries
- List beneficiaries for a customer

## Loans
- Apply for a loan
- Approve or reject a loan (ADMIN only)
- Get loans by ID, by customer, or all loans

---

# Tech stack
- Java 21
- Spring Boot 4.x
- Spring Security, JWT
- Spring Data JPA, Hibernate
- PostgreSQL
- Docker, Docker Compose
- Lombok
- OpenAPI / Swagger
- JUnit 5, Mockito

# Project structure
```
src
    |__config
    |__controller
    |__dto
    |__entity
    |__enums
    |__exception
    |__mapper
    |__repository
    |__security
    |__service
       |__impl
```

---

# Configuration

Secrets are read from environment variables and are never committed.

| Variable | Purpose | Default |
|---|---|---|
| `JWT_SECRET` | Base64-encoded signing key (at least 32 bytes) | none, required |
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/fincore` |
| `DB_USERNAME` | Database user | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` (local only) |

Generate a JWT key:
```bash
openssl rand -base64 32
```

For Docker, copy `.env.example` to `.env` and fill in the values.

---

# Running locally

```bash
git clone <repository-url>
cd <repository-folder>
export JWT_SECRET=$(openssl rand -base64 32)
mvn spring-boot:run
```

# Running with Docker

```bash
cp .env.example .env      # then set JWT_SECRET
mvn clean package -DskipTests
docker compose up --build
```

```bash
docker compose down
```

# Running the tests

```bash
mvn test -Dtest=TransactionServiceImplTest
```

The unit tests cover transfers (success, insufficient balance, same account, missing account) and withdrawals.

---

# Authentication

Get a token from the login API and send it with every request:

```
Authorization: Bearer <JWT_TOKEN>
```

New users are registered with the `CUSTOMER` role. To make a user an admin for loan approval:

```sql
UPDATE users
SET role_id = (SELECT id FROM roles WHERE role_name = 'ROLE_ADMIN')
WHERE email = 'admin@example.com';
```

# API documentation

Swagger UI:
```
http://localhost:8085/swagger-ui/index.html
```

---

# REST APIs

## Authentication
- POST /api/auth/register
- POST /api/auth/login

## Customers
- POST /api/customers
- GET /api/customers
- GET /api/customers/{id}
- GET /api/customers/search
- PUT /api/customers/{id}
- DELETE /api/customers/{id}

## Accounts
- POST /api/v1/accounts
- GET /api/v1/accounts/{id}
- GET /api/v1/accounts/account-number/{accountNumber}
- GET /api/v1/accounts/customer/{customerId}
- PATCH /api/v1/accounts/{id}/freeze
- PATCH /api/v1/accounts/{id}/close

## Transactions
- POST /api/v1/transactions/deposit
- POST /api/v1/transactions/withdraw
- POST /api/v1/transactions/transfer
- GET /api/v1/transactions/account/{accountId}

## Beneficiaries
- POST /api/v1/beneficiaries
- PUT /api/v1/beneficiaries/{id}
- DELETE /api/v1/beneficiaries/{id}
- GET /api/v1/beneficiaries/customer/{customerId}

## Loans
- POST /api/v1/loans/apply
- PATCH /api/v1/loans/{loanId}/approve (ADMIN)
- PATCH /api/v1/loans/{loanId}/reject (ADMIN)
- GET /api/v1/loans
- GET /api/v1/loans/{loanId}
- GET /api/v1/loans/customer/{customerId}

---

# Future enhancements

- Optimistic locking on accounts for concurrent transfers
- AI banking assistant and RAG-based banking FAQ
- Transaction insights and spending analysis
- Email notifications
- Redis caching
- CI/CD pipeline and Kubernetes deployment

---

# Author

**Siva Sankar Vallepu**
Software Engineer | Java | Spring Boot | PostgreSQL | Docker
