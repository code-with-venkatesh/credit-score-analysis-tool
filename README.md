# Credit Score Analysis Tool

A learning project that demonstrates a microservices-based credit score analysis system for a fictional bank, Nordhamn Bank.

A bank officer can log in, start a credit check for a customer, collect financial data, calculate a credit score, generate a report, and receive the result by email.

## Technologies

- Java 25
- Spring Boot 4.2
- Spring Cloud
- Apache Kafka
- MySQL 8.4
- Redis 8
- Docker Compose
- JWT authentication
- Flyway database migrations
- Mailpit for local email testing

## Services

| Service | Port | Purpose |
|---|---:|---|
| API Gateway | 8080 | Main entry point for API requests |
| User Service | 8081 | Officer login and JWT token generation |
| Data Collection Service | 8082 | Customers, financial records, and credit bureau requests |
| Credit Scoring Service | 8083 | Calculates and stores credit scores |
| Report Service | 8084 | Creates reports and sends emails |
| Mailpit | 8025 | Local email inbox |
| Credit Bureau | 8090 | Simulated external credit bureau |

## Requirements

Install:

- Docker Desktop
- Git

Docker Desktop must be running before starting the project.

## Start the application

Open PowerShell in the folder containing `docker-compose.yml`:

```powershell
cd "C:\path\to\credit-score-analysis-tool"
```

Start all services:

```powershell
docker compose up --build --wait
```

Check the service status:

```powershell
docker compose ps
```

All application services should show `Healthy`.

## Stop the application

Stop the containers while keeping database data:

```powershell
docker compose down
```

Stop the containers and delete all stored database data:

```powershell
docker compose down -v
```

## Demo users

| Email | Password | Role |
|---|---|---|
| anna@nordhamn.example | Officer@123 | OFFICER |
| maja@nordhamn.example | Manager@123 | MANAGER |

These accounts are created by the Flyway migration in:

```text
user-service/src/main/resources/db/migration/V1__officers.sql
```

## Using the API with Insomnia

The project does not include a graphical user interface. Use Insomnia, Postman, or another HTTP client.

### 1. Login

Create a `POST` request:

```text
http://localhost:8080/api/auth/login
```

Set the body type to JSON:

```json
{
  "email": "anna@nordhamn.example",
  "password": "Officer@123"
}
```

Send the request and copy the returned `token`.

### 2. Start a credit check

Create a `POST` request:

```text
http://localhost:8080/api/customers/1/credit-check
```

In the **Auth** tab, select **Bearer Token** and paste the token from the login response.

Send the request. A successful response contains a request ID:

```json
{
  "requestId": "generated-request-id",
  "bureauDataAvailable": true
}
```

Available sample customers:

| ID | Customer |
|---:|---|
| 1 | Erik Holm |
| 2 | Sara Nyberg |
| 3 | Johan Ek |

### 3. View the latest report

Create a `GET` request:

```text
http://localhost:8080/api/reports/1/latest
```

Use the same Bearer Token authorization.

### 4. View the email

Open Mailpit:

```text
http://localhost:8025
```

The report email sent to the officer will appear there.

## Architecture

```text
Officer
  |
  v
API Gateway
  |
  +--> User Service
  |
  +--> Data Collection Service
          |
          +--> Credit Bureau
          |
          +--> Outbox Database
                    |
                    v
                  Kafka
                    |
                    v
          Credit Scoring Service
                    |
                    v
                  Kafka
                    |
                    v
             Report Service
                    |
                    +--> MySQL
                    +--> Mailpit
```

Kafka is used for communication between the data collection, scoring, and report services.

The data collection service uses an outbox pattern so that financial records and Kafka events are saved reliably in the same database transaction.

## Project structure

```text
api-gateway/
user-service/
data-collection-service/
credit-scoring-service/
report-service/
infra/
docker-compose.yml
Dockerfile
pom.xml
README.md
```

## Database migrations

Each service owns its own database and database migrations:

```text
user-service/src/main/resources/db/migration/
data-collection-service/src/main/resources/db/migration/
credit-scoring-service/src/main/resources/db/migration/
report-service/src/main/resources/db/migration/
```

Flyway runs these migrations automatically when the services start.

## Useful commands

View application logs:

```powershell
docker compose logs -f
```

View logs for one service:

```powershell
docker compose logs -f data-collection-service
```

Restart the application:

```powershell
docker compose down
docker compose up --build --wait
```

## License

This project is intended for learning and demonstration purposes.
