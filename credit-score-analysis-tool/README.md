# Credit Score Analysis Tool

A learning project with 5 Spring Boot services. **Nordhamn Bank is an invented client.**

A bank officer starts a credit check for a customer. The tool collects the customer's records, asks the credit bureau,
calculates a score from 300 to 850, and emails a report to the officer.

| | |
|---|---|
| Java 25, Spring Boot 4.2, Spring Cloud 2026.0 | the 5 services |
| Kafka | events between the services |
| MySQL 8.4 | one database for each service |
| Redis 8 | the latest score of a customer |

## Start it

You need only Docker Desktop, with about 4 GB of memory.

```
docker compose up --build --wait
```

The first start takes some minutes, because Docker downloads everything. Then open `requests.http` and run the requests,
and open http://localhost:8025 to see the emails.

| Login | Password | Role |
|---|---|---|
| anna@nordhamn.example | Officer@123 | OFFICER |
| maja@nordhamn.example | Manager@123 | MANAGER |

| Customer | What to expect |
|---|---|
| 1 Erik Holm | 850, low risk |
| 2 Sara Nyberg | 620, medium risk |
| 3 Johan Ek | 360, high risk |

Stop it and delete the data: `docker compose down -v`

## The services

| Service | Port | Work |
|---|---|---|
| api-gateway | 8080 | the only door for the browser, checks the token |
| user-service | 8081 | login, gives the token |
| data-collection-service | 8082 | customers, bank records, credit bureau |
| credit-scoring-service | 8083 | calculates the score |
| report-service | 8084 | makes the report and sends the email |

## Break it and see what happens

Follow one credit check through all the services with its request id:

```
docker compose logs | grep <requestId>          (Windows PowerShell: docker compose logs | Select-String <requestId>)
```

1. **The same message comes 2 times.** This sends the first message again. You still get only one email.
   ```
   docker compose exec kafka sh /scripts/send-again.sh
   ```
2. **Kafka is down.** Run `docker compose stop kafka`, start a credit check, then run `docker compose start kafka`. The report comes a few seconds later.
3. **The credit bureau is slow.** Run "Make the credit bureau slow" in `requests.http`, then start 7 credit checks. The first ones take 2 seconds, the last ones are fast.
4. **Redis is down.** Run `docker compose stop redis` and read a score. It still works, only slower.
5. **One message is broken.**
   ```
   docker compose exec kafka sh /scripts/send-broken.sh
   ```
   Credit checks still work. The broken message is in the topic `financial-data-updated-dlt`.

## Tests

With Java 25, Maven and Docker on your computer:

```
mvn test       unit tests, fast
mvn verify     also the *IT tests with real MySQL, Kafka and Redis in Docker
```
