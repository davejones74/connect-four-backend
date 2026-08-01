# Connect4Backend

A Spring Boot REST backend for the classic Connect 4 game. The server is responsible for persisting games, tracking moves, and validating board state; the frontend is expected to handle presentation and the drop-piece animation.

## Tech Stack

- **Java 26** with Gradle (wrapper included) and Spring Boot 4.1.0
- **Spring Web** - REST endpoints
- **Spring Data JPA** - persistence
- **Flyway** - schema migrations
- **PostgreSQL** - production database
- **H2** (in-memory, PostgreSQL compatibility mode) - test database
- **Docker** - containerised deployment

## Project Layout

```
src/main/java/com/github/davejones74/connect4/
  Connect4BackendApplication.java   # Spring Boot entry point
  HomeController.java               # GET / - simple welcome endpoint
src/main/resources/
  application.properties            # Server, datasource, JPA and Flyway config
  db/migration/V1__create_connect4_schema.sql   # Initial schema
src/test/                           # Spring Boot test context (H2 based)
```

## Data Model

The board is a 7-column by 6-row grid persisted as a fixed-width string of 42 characters in row-major order (top row first, left to right). Each character represents one cell:

- `E` - empty
- `R` - red (player 1)
- `Y` - yellow (player 2)

### Tables

- **game** - one row per game. Stores the game type (`HUMAN_VS_HUMAN`, `HUMAN_VS_AI`), status (`IN_PROGRESS`, `COMPLETED`, `ARCHIVED`), player names, the board string, whose turn it is, the winner (`NULL` = in progress, `0` = draw), and timestamps.
- **game_move** - move history for each game. Records the player, the board column (1-7), and the move number (unique per game), enabling replay and validation.

Schema migration V1 also creates indexes on `game.status` and `game.updated_at`, plus `game_move.game_id`.

## Configuration

Production settings are in `src/main/resources/application.properties`:

| Property | Value |
| --- | --- |
| `server.port` | `8080` |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/connect4` |
| `spring.datasource.username` | `connect4` |
| `spring.datasource.password` | `connect4` |
| `spring.jpa.hibernate.ddl-auto` | `validate` |
| `spring.flyway.enabled` | `true` |

The test configuration (`src/test/resources/application.properties`) uses an in-memory H2 database in PostgreSQL mode with Flyway disabled and `ddl-auto=create-drop`, so tests run without an external database.

## Building and Running

Requirements: JDK 26 and a running PostgreSQL instance with a `connect4` database and matching credentials.

```bash
# Build
./gradlew build

# Run the application (listens on port 8080)
./gradlew bootRun
```

Once running, `GET http://localhost:8080/` returns a welcome message.

### Stopping the server

A convenience Gradle task stops whatever process is listening on port 8080:

```bash
./gradlew stopTomcat
```

### Tests

```bash
./gradlew test
```

The tests run against the embedded H2 database and do not require PostgreSQL.

## Docker

A `Dockerfile` is included. It builds an image from the official OpenJDK 26 slim runtime, copies the boot JAR, exposes port 8080, and runs the application:

```bash
# Build the jar first
./gradlew bootJar

# Build the image
docker build -t connect4backend .

# Run it
docker run -p 8080:8080 connect4backend
```
