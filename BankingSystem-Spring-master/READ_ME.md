# BankingSystem

A transactional backend banking engine built with **Java 21**, **Spring Boot 4**, **Spring Data JPA (Hibernate)**, and **PostgreSQL**. Designed for financial integrity, concurrency safety, immutable auditing, and automated treasury operations.

This system acts as the **core ledger and settlement layer** in a planned multi-service ecosystem alongside **PaymentSystem** and **RentalSystem**, communicating via synchronous REST APIs (`@HttpExchange`) and asynchronous webhooks.

## Engineering Evolution (Why This Project Exists)

Rather than jumping straight into framework abstractions, this project was intentionally built in **three progressive iterations**—always backed by a relational database—to master what Spring Boot automates under the hood:

1. **v1 — Console-Based Banking System (Pure Java + JDBC):** Focused on OOP fundamentals, input validation, `BigDecimal` arithmetic, domain rules, and direct relational database integration using raw JDBC and SQL queries against PostgreSQL.

2. **v2 — JDBC + Hibernate ORM (Manual Persistence):** Evolved persistence to Hibernate ORM with manual `SessionFactory` management (`HibernateUtil`), DAO layers, explicit transaction boundaries, and BCrypt password hashing.

3. **v3 — Spring Boot 4 REST API (Current):** Migrated to a production-style layered architecture with Spring MVC, Spring Data JPA, Jakarta Bean Validation, declarative `@Transactional` boundaries, pessimistic locking (`PESSIMISTIC_WRITE`), scheduled treasury jobs (`@Scheduled`), and declarative HTTP clients (`@HttpExchange`).

## Tech Stack

* **Language:** Java 21

* **Framework:** Spring Boot 4.0.1 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)

* **Database:** PostgreSQL (dedicated `banking` schema with native ENUMs and strict `CHECK` constraints)

* **Persistence / ORM:** Hibernate / Spring Data JPA (`ddl-auto=validate`)

* **Security:** `jBCrypt` (salted password hashing stored in an isolated credentials table)

* **Scheduling:** Spring Task Scheduling (`@EnableScheduling` / `@Scheduled`)

* **Build Tool:** Maven

## Architecture & Project Structure

The codebase follows a clean, layered architecture where controllers handle HTTP contracts, services orchestrate `@Transactional` workflows and locks, utilities remain pure and stateless, and repositories manage persistence and locking.

```
BankingSystem/
├── src/main/java/org/example/
│   ├── BankApplication.java               # Entry point (@SpringBootApplication, @EnableScheduling)
│   ├── clients/
│   │   └── PayRequestWebHookClient.java   # Declarative @HttpExchange webhook client
│   ├── controllers/
│   │   ├── AccountController.java         # Account registration & login endpoints
│   │   ├── PaymentRequestController.java  # External PIX/Boleto payment request creation
│   │   └── TransactionController.java     # Deposit, withdraw, transfer & card payment endpoints
│   ├── dto/
│   │   ├── ValidationPatterns.java        # Centralized Regex patterns
│   │   ├── records/                       # Immutable Java records (CardPayment, NewPaymentRequest, PaymentWebHookUpdate)
│   │   ├── requests/                      # Validated inbound DTOs
│   │   └── responses/                     # Ordered JSON response DTOs
│   ├── entities/                          # JPA entities mapped to PostgreSQL `banking` schema
│   ├── enums/                             # Domain enums mapped to PostgreSQL native ENUM types
│   ├── exceptions/                        # Custom domain exceptions & GlobalExceptionHandler (@RestControllerAdvice)
│   ├── repositories/                      # Spring Data JPA repositories with PESSIMISTIC_WRITE queries
│   ├── services/
│   │   ├── AccountService.java            # Account onboarding & authentication
│   │   ├── BankTreasuryService.java       # Automated overnight sweep & yield simulation
│   │   ├── PaymentRequestService.java     # External payment request generation (PIX/Boleto)
│   │   └── TransactionService.java        # Core financial operations & ledger/audit orchestration
│   └── utility/
│       ├── AccountValidator.java          # Document & uniqueness validation
│       ├── CardNumberGenerator.java       # BIN + Luhn check-digit unique card generator
│       ├── PaymentCodeGenerator.java      # PIX Copia e Cola & Boleto Linha Digitável generator
│       └── TransferRequestUtils.java      # Multi-identifier recipient extraction
├── src/main/resources/
│   └── application.properties             # Datasource, JPA, scheduler & treasury configuration
├── bankingSchema.sql                      # Complete PostgreSQL schema, ENUMs & CHECK constraints
├── requests.http                          # Ready-to-run HTTP client requests for local testing
└── pom.xml

```

## Core Business Rules & Technical Highlights

### 1. Concurrency Safety (`PESSIMISTIC_WRITE`)

All balance-mutating operations (deposits, withdrawals, transfers, card payments, and treasury rebalancing) acquire row-level database locks (`SELECT ... FOR UPDATE` via `@Lock(LockModeType.PESSIMISTIC_WRITE)`) before reading or updating balances, preventing race conditions and double-spending under concurrent requests.

### 2. Double-Layer Auditing & Immutability

* **`financial_ledger`:** Append-only ledger recording every **approved** financial movement (`DEPOSIT`, `WITHDRAW`, `TRANSFER`, `PAYMENT_REQUEST`, `CARD_PAYMENT`, `API_FEE`, `OVERNIGHT_INVESTMENT`, `OVERNIGHT_PROFIT`, `OVERNIGHT_REDEMPTION`, `REIMBURSEMENT`). Columns are marked `updatable = false`.

* **`audit_logs`:** Immutable attempt log recording **every** outcome (`SUCCESS`, `FAILED`, `PENDING`), capturing `failure_reason` (e.g., `INSUFFICIENT_BALANCE`, `ACCOUNT_FROZEN`, `RECIPIENT_ACCOUNT_NOT_FOUND`), `external_reference` (UUID), and `card_number` when applicable.

* **Controlled Rollback:** Service methods explicitly configure `noRollbackFor` on business exceptions so that failed attempts remain permanently persisted in `transactions` and `audit_logs`.

### 3. Account Segregation & Credential Isolation

* **Account Types:** `PERSON` (CPF, 11 digits), `BUSINESS` (CNPJ, 14 digits), `BANK_REVENUE_ACCOUNT` (internal ID `5000`), and `EXTERNAL_INVESTMENT_ACCOUNT` (internal ID `6000`).

* **Isolated Credentials:** Hashed passwords (BCrypt, 60-character constraint) live in `banking.account_credentials`, decoupled from the core `banking.accounts` table.

* **Unique Card Generation:** Every account automatically receives a 16-digit card number generated with a fixed BIN (`415301`) and a valid **Luhn check digit**.

### 4. Multi-Identifier Transfers & Payment Codes

* **Flexible Transfers:** Transfers accept **exactly one** recipient identifier enforced by Bean Validation (`@AssertTrue`): `recipientAccount`, `recipientPhone`, `recipientEmail`, or `recipientDocument` (CPF/CNPJ).

* **Payment Code Generation:** Generates structured **PIX "Copia e Cola"** payloads (embedding recipient account and `txId` from `externalReference`) and 47-digit **Boleto "Linha Digitável"** strings for external `PaymentRequest` calls.

### 5. Automated Treasury & Overnight Yield Engine (`@Scheduled`)

Customer deposits represent bank liabilities. `BankTreasuryService` manages a single-row `bank_treasury` entity (`liquid_reserve` and `overnight_investment`) via two scheduled jobs (timezone `America/Recife`):

* **`dailyRebalanceAndInvestment()`:** Aggregates all `PERSON` and `BUSINESS` balances, reserves **30%** as `liquid_reserve`, sweeps **70%** into `EXTERNAL_INVESTMENT_ACCOUNT` (minimum threshold `> 1000.00`), and records ledger + audit entries.

* **`dailyInvestmentProfit()`:** Simulates overnight yield using the configurable daily rate (`treasury.overnight-daily-rate=0.000508`, benchmarked to \~13.65% p.a. Selic/CDI), transfers profit to `BANK_REVENUE_ACCOUNT`, redeems principal back to `liquid_reserve`, and logs all movements.

## Database Schema (`banking`)

The database enforces strict domain integrity directly at the PostgreSQL level via **native ENUM types** and **`CHECK` constraints** (matching Hibernate's `ddl-auto=validate`):

| Table | Responsibility | 
| ----- | ----- | 
| `banking.accounts` | Core customer & internal accounts, enforcing CPF/CNPJ exclusivity by `account_type` and valid status timestamps. | 
| `banking.account_credentials` | Isolated 60-char BCrypt password hashes linked 1:1 to `accounts`. | 
| `banking.transactions` | Transaction lifecycle (`PENDING`, `APPROVED`, `EXPIRED`, `CANCELED`, `FAILED`) with strict party & `payment_method` checks. | 
| `banking.payment_requests` | External B2B payment requests (`PIX`, `BOLETO`) with unique `external_reference` (UUID), `payment_code`, and 3-day default expiration. | 
| `banking.financial_ledger` | Immutable record of all settled financial entries (`unique` per `transaction_id`). | 
| `banking.audit_logs` | Immutable audit trail of all attempted operations (successes, failures, and pending requests). | 
| `banking.bank_treasury` | Single-row (`id = 1`) treasury state tracking liquid reserve vs. overnight investments. | 

## REST API Endpoints

### Accounts (`/accounts`)

| Method | Endpoint | Description | Status | 
| ----- | ----- | ----- | ----- | 
| `POST` | `/accounts/register` | Create a new `PERSON` or `BUSINESS` account with auto-generated Luhn card number | `201 Created` | 
| `POST` | `/accounts/login` | Authenticate using document (CPF/CNPJ) and password | `200 OK` | 

### Transactions (`/transactions`)

| Method | Endpoint | Description | Status | 
| ----- | ----- | ----- | ----- | 
| `POST` | `/transactions/{accountNumber}/deposit` | Deposit funds into an active account | `200 OK` | 
| `POST` | `/transactions/{accountNumber}/withdraw` | Withdraw funds (checks status & balance under lock) | `200 OK` | 
| `POST` | `/transactions/{accountNumber}/transfer` | Transfer using account number, phone, email, or CPF/CNPJ | `200 OK` | 
| `POST` | `/transactions/{accountNumber}/cardpayment` | Process a card payment with `externalReference` (UUID) and card number | `200 OK` | 

### External Payment API (`/api/payments`)

| Method | Endpoint | Description | Status | 
| ----- | ----- | ----- | ----- | 
| `POST` | `/api/payments/{id}/new` | Create a `PIX` or `BOLETO` payment request and return generated payment code | `201 Created` | 

## Getting Started (Local Setup)

### Prerequisites

* **Java JDK 21**

* **Maven**

* **PostgreSQL**

### 1. Clone the repository

```
git clone https://github.com/bastosarthur/BankingSystem.git
cd BankingSystem

```

### 2. Create the database and schema

```
CREATE DATABASE banking;
CREATE SCHEMA banking;

```

Execute `bankingSchema.sql` inside the `banking` schema:

```
psql -U postgres -d banking -f bankingSchema.sql

```

### 3. Configure environment variables

The application reads database credentials from environment variables (`application.properties`):

| Variable | Example | 
| ----- | ----- | 
| `DB_USERNAME` | `postgres` | 
| `DB_PASSWORD` | `your_local_password` | 

*(Optional)* Configure treasury cron expressions in `application.properties` (`treasury.sweep.cron` and `treasury.return.cron`). They default to `-` (disabled) for safe local development.

### 4. Run the application

```
mvn spring-boot:run

```

Use the included `requests.http` file in IntelliJ IDEA (or Postman/Insomnia) to test all endpoints.

## Ecosystem Architecture & Roadmap

`BankingSystem` is designed to operate independently alongside **PaymentSystem** and **RentalSystem**, deployed as **separate microservices on AWS (EC2 + RDS PostgreSQL)**.

* \[ \] **Synchronous Checkout Flow (`@HttpExchange`):** `RentalSystem` → `PaymentSystem` → `BankingSystem` for instant PIX/Boleto code generation.

* \[ \] **Asynchronous Webhook Confirmation (Signed POST + HMAC):** Notify `PaymentSystem` (using `externalReference`) when a customer settles a payment, cascading confirmation to `RentalSystem`.

* \[ \] **Synchronous Merchant Payouts:** Direct settlement calls from `PaymentSystem` splitting net transfer and platform fee atomically.

* \[ \] **Fee Automation:** Scheduled monthly account maintenance fee and per-request B2B API fee (`R$ 0.50` to `BANK_REVENUE_ACCOUNT`).

* \[ \] **Security & Testing:** Spring Security + JWT authentication and automated unit/integration test suites (JUnit 5 & Mockito).

* \[ \] **Cloud Deployment:** Containerization (Docker) and independent deployments on AWS EC2 + RDS PostgreSQL.

* \[ \] **Restore Read/Query Endpoints:** Re-expose transaction history, date filtering, and balance lookup endpoints migrated from v2.

## Disclaimer

This project was developed for educational and portfolio purposes to demonstrate backend engineering, transactional integrity, and relational database design. It is not audited for production banking use.