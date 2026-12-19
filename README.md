# Data Import Hub

A Spring Boot 4 web application to **import CSV and JSON files into datasets** and **monitor every import job**
(status, valid rows, rejected rows, first error, data preview).

Each uploaded file is processed in the background on its own **Java 21 virtual thread**, so several files can be
imported at the same time.

> Java module project – IRM 2, École Polytechnique Internationale (2026-2027).

---

## Features

| Module | Features |
|---|---|
| **Datasets** | Create a dataset (validated form), list datasets, view details, delete a dataset and all its imports |
| **Imports** | Upload one or several `.csv` / `.json` files, automatic format and delimiter (`,` / `;`) detection, background processing on virtual threads |
| **Monitoring** | Dashboard with statistics, list of all jobs, job details (status, counts, duration, first error), preview of the first 50 imported rows, auto-refresh while a job is running |
| **REST API** | `GET /api/datasets`, `GET /api/datasets/{id}`, `GET /api/jobs`, `GET /api/jobs/{id}` (JSON, 404 as JSON error) |

### Actors

| Actor | Can do |
|---|---|
| **Data Engineer** | Create / delete datasets, upload files, follow the imports |
| **Data Analyst** | Browse datasets, jobs and imported rows (read-only) |
| **External system** | Read job statuses through the REST API |

### Import workflow

```
Upload file ──► ImportSource.of() ──► job PENDING ──► virtual thread
                 (.csv / .json?)          │
                 unsupported → error      ▼
                                       RUNNING ──► parser ──► save valid rows
                                                               │
                                     SUCCESS ◄── all rows valid ┤
                                     PARTIAL ◄── some rejected  ┤
                                     FAILED  ◄── nothing valid / error
```

---

## Tech stack

- **Java 25**, **Spring Boot 4.2** (Spring MVC, Spring Data JPA, Bean Validation)
- **Thymeleaf** + Bootstrap 5 for the views
- **H2** database (file `./data/importhub`, console at `/h2-console`)
- **JUnit 5**, **Mockito**, **AssertJ**, **MockMvc** for the tests

## Architecture (MVC)

```
src/main/java/com/azzaghanmi/dataimporthub
├── config/        ImportExecutorConfig      → virtual-thread executor bean
├── domain/        sealed types + records    → ImportSource, ParseOutcome, ImportResult, ImportContext
├── parser/        FileParser + CSV/JSON     → one class per format, ParserRegistry
├── model/         JPA entities (Model)      → Dataset, ImportJob, DataRow
├── repository/    Spring Data interfaces
├── service/       business logic            → DatasetService, ImportJobService, ImportProcessor
├── dto/           form object + API records
├── exception/     custom exceptions
└── web/
    ├── ui/        @Controller (Thymeleaf)   → Controller of MVC
    └── api/       @RestController (JSON)
src/main/resources/templates                 → View of MVC (Thymeleaf pages + fragments)
```

## Course concepts used

| Concept | Where |
|---|---|
| **Sealed interfaces** (Java 21) | `ImportSource`, `ParseOutcome`, `ImportResult` |
| **Records** | `CsvSource`, `JsonSource`, `ParsedRow`, `RejectedRow`, `Success`…, API DTOs |
| **Record patterns** (`instanceof`, `switch`, nested, `_`) | `ImportSource.format()`, `ImportResult.from()`, `ImportJob.complete()`, parsers, `ImportProcessor` |
| **Virtual threads** | `ImportExecutorConfig` (`newVirtualThreadPerTaskExecutor`), `spring.threads.virtual.enabled` |
| **Flexible constructor bodies** (Java 25, JEP 513) | `UnsupportedFileException`, `ResourceNotFoundException` |
| **Scoped values** (Java 25, JEP 506) | `ImportContext.CURRENT_JOB_ID`, bound in `ImportProcessor` |
| **Module import declarations** (Java 25, JEP 511) | `CsvFileParser` (`import module java.base;`) |
| **MVC** (Jakarta EE / Spring) | `model` + `templates` + `web.ui` controllers |
| **IoC / Dependency Injection**, `@Qualifier` | constructor injection everywhere, `@Qualifier("importExecutor")` |
| **Thymeleaf** | `${}`, `*{}`, `@{}`, `~{}`, `th:each` + `iterStat`, `th:if` / `th:unless`, `th:switch`, `th:object` / `th:field` / `th:errors`, `th:fragment` / `th:replace` |
| **SOLID** | SRP (one parser per format, processor vs service), OCP (`FileParser` + `ParserRegistry`), LSP (parsers are interchangeable), ISP (small `FileParser` interface), DIP (controllers depend on service interfaces) |
| **Unit tests** (JUnit + AssertJ) | `ImportSourceTest`, `ImportResultTest`, `CsvFileParserTest`, `JsonFileParserTest`, `ParserRegistryTest` |
| **Mocks** (Mockito: `@Mock`, `@InjectMocks`, `@Captor`, `verify`, `never`) | `ImportProcessorTest`, `DatasetServiceImplTest`, `ImportJobServiceImplTest` |
| **Web tests** (MockMvc, `@WebMvcTest`, `@MockitoBean`) | `ImportApiControllerTest`, `DatasetControllerTest` |
| **Integration test** (`@SpringBootTest`) | `ImportFlowIntegrationTest` |

---

## Run the application

Requirements: **JDK 25**. Maven is not needed: the project ships with the Maven Wrapper.

```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Then open <http://localhost:8080>. Sample files are in [`samples/`](samples).

H2 console: <http://localhost:8080/h2-console> – JDBC URL `jdbc:h2:file:./data/importhub`, user `sa`, empty password.

## Run the tests

```powershell
.\mvnw.cmd test
```

Result: **51 tests, 0 failures**.
