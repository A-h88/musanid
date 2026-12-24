# Musanid – Smart IT Helpdesk

CS3809 Software Implementation Systems – semester project.

Employees report IT problems in their own words. Musanid **classifies each ticket automatically**
(Naive Bayes text classifier, English and Arabic), **sets its priority** with clear rules, and
**suggests a self-service solution** from the knowledge base. Technicians work from a queue sorted by
urgency, and admins follow the numbers on a dashboard.

## Tech stack
| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3 (Web MVC, Data JPA, Security, Validation) |
| UI | Thymeleaf server-side pages + CSS |
| Database | MySQL 8 (H2 in-memory for the `dev` profile and tests) |
| Tests | JUnit 5, Mockito, AssertJ, Spring MockMvc, TestRestTemplate |
| CI | GitHub Actions |

## Run it

### Option A – quick start, no database install (H2 in memory)
Requirements: **JDK 17+** and **Maven 3.9+** (or use IntelliJ IDEA, which includes Maven).
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Open http://localhost:8080

### Option B – with MySQL (real setup)
1. Start MySQL. With Docker: `docker compose up -d`
   (or create a database `musanid` and a user `musanid` / `musanid_pass` in your own MySQL).
2. Run:
```bash
mvn spring-boot:run
```
Other credentials can be given with environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`.
Tables are created automatically. The script `docs/database/schema.sql` shows the same schema.

### Build a jar
```bash
mvn clean package
java -jar target/helpdesk-1.0.0.jar --spring.profiles.active=dev
```

## Demo accounts (created on first start)
| Role | Email | Password |
|---|---|---|
| Employee | employee@musanid.local | Employee123 |
| Technician | tech@musanid.local | Tech12345 |
| Admin | admin@musanid.local | Admin12345 |

Change these passwords before any real use.

## Run the tests
```bash
mvn test
```
| Type | Test class |
|---|---|
| Unit | `NaiveBayesClassifierTest`, `PriorityEstimatorTest`, `SolutionSuggesterTest`, `TicketStatusTest`, `TicketServiceTest` |
| Input validation | `ValidationTest` |
| Integration (API + security + DB) | `TicketApiIntegrationTest`, `WebSecurityTest` |
| Automated system test (real HTTP server) | `HelpdeskSystemTest` |

## REST API (HTTP Basic authentication)
| Method | Path | Description | Roles |
|---|---|---|---|
| GET | `/api/tickets` | Tickets visible to the caller | all |
| GET | `/api/tickets/{id}` | One ticket | owner, technician, admin |
| POST | `/api/tickets` | Create ticket → `201 Created` | all |
| PATCH | `/api/tickets/{id}/status` | Change status | rules per role |
| POST | `/api/tickets/{id}/comments` | Add comment | owner, technician, admin |
| POST | `/api/classify` | Preview AI category, priority, suggestions | all |
| GET | `/api/stats` | Dashboard numbers | admin |

Example:
```bash
curl -u employee@musanid.local:Employee123 -H "Content-Type: application/json" \
     -d '{"title":"Printer jam","description":"Printer on floor 2 has a paper jam","affectedUsers":1}' \
     http://localhost:8080/api/tickets
```

## Project structure
```
src/main/java/com/musanid/helpdesk
├── ai/          Naive Bayes classifier, priority rules, solution suggester (plain Java)
├── config/      security, AI beans, demo data
├── domain/      JPA entities and enums
├── exception/   custom exceptions
├── repository/  Spring Data repositories
├── service/     business logic
└── web/         page controllers, REST API, DTOs, error handlers
```

See `AI_ACKNOWLEDGEMENT.md` and `CONTRIBUTING.md`.

## Team
| Member | Student ID | Role |
|---|---|---|
| Ahmed Oun Al-Shareef | 445002931 | Product Owner – authentication, security, roles |
| Maher Abdulrahman Al-Otaibi | 445001368 | Scrum Master – tickets, validation, error handling |
| Mohammed Mater Al-Homrani | 445001406 | AI Developer – classifier, priority rules, suggestions |
| Talal Dakhilallah Al-Otaibi | 446011932 | Backend / API – REST API, technician workflow, dashboard |
| Osama Nabil Al-Harbi | 445000933 | QA and DevOps – database, tests, CI, deployment |
