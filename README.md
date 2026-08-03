# Connect4Backend

A Spring Boot REST backend for the classic Connect 4 game. The server is responsible for persisting games, tracking moves, and validating board state; the frontend is expected to handle presentation and the drop-piece animation.

## Tech Stack

- **Java 26** with Gradle (wrapper included) and Spring Boot 4.1.0
- **Spring Web** - REST endpoints
- **Spring Data JPA** - persistence
- **Flyway** - schema migrations
- **PostgreSQL** - production database
- **H2** (in-memory, PostgreSQL compatibility mode) - test database
- **springdoc-openapi** - auto-generated Swagger UI / OpenAPI docs
- **Docker** - containerised deployment

## Project Layout

```
src/main/java/com/github/davejones74/connect4/
  Connect4BackendApplication.java   # Spring Boot entry point
  HomeController.java               # GET / - simple welcome endpoint
  config/OpenApiConfig.java         # Swagger / OpenAPI definition
  controller/                      # REST controllers (games, gameboards)
  dto/                             # Request / response records
  entity/                          # JPA entities (Game, GameBoard) + enums
  exception/                       # Global error handling -> HTTP 400
  repository/                      # Spring Data JPA repositories
  service/                         # Business logic
src/main/resources/
  application.properties            # Server, datasource, JPA and Flyway config
  db/migration/                    # Flyway schema migrations (V1, V2, V3)
src/test/                           # Spring Boot test context (H2 based)
```

## Data Model

The board is a 7-column by 6-row grid persisted as a fixed-width string of 42 characters in row-major order (top row first, left to right). Each character represents one cell:

- `E` - empty
- `R` - red (player 1)
- `Y` - yellow (player 2)

### Tables

- **game** - one row per game. Stores the game type (`HUMAN_VS_HUMAN`, `HUMAN_VS_AI`), status (`IN_PROGRESS`, `COMPLETED`, `ARCHIVED`), the player 1 / player 2 types (`HUMAN` or `AI`) with an optional AI level (`A1`-`A10`, `NULL` for a human player), player names, whose turn it is, the winner (`NULL` = in progress, `0` = draw), and timestamps.
- **game_board** - the 7x6 board for a game (one per game, `game_id` unique). Stores the 42-character board string and timestamps.
- **game_move** - move history for each game. Records the player, the board column (1-7), and the move number (unique per game), enabling replay and validation.

Migration V1 creates the `game`, `game_move` tables and their indexes. V2 adds the per-player type (`HUMAN`/`AI`) and AI difficulty level (`A1`-`A10`) columns to the `game` table. V3 normalises the board out of `game` into the new `game_board` table, migrating existing board data before dropping the old `game.board` column.

## Configuration

Production settings are in `src/main/resources/application.properties`:

| Property | Env var override | Default |
| --- | --- | --- |
| `server.port` | - | `8080` |
| `spring.datasource.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/connect4` |
| `spring.datasource.username` | `DB_USERNAME` | `connect4` |
| `spring.datasource.password` | `DB_PASSWORD` | `connect4` |
| `spring.jpa.hibernate.ddl-auto` | - | `validate` |
| `spring.flyway.enabled` | - | `true` |

The test configuration (`src/test/resources/application.properties`) uses an in-memory H2 database in PostgreSQL mode with Flyway disabled and `ddl-auto=create-drop`, so tests run without an external database.

## Building and Running

Requirements: JDK 26 and a running PostgreSQL instance with a `connect4` database and matching credentials.

```bash
# Build
./gradlew build

# Run the application (listens on port 8080)
./gradlew bootRun
```

Once running, `GET http://localhost:8080/` returns a welcome message. The auto-generated Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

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

## REST API

All endpoints are under `/api`. A JSON body is expected for `POST`/`PUT` requests. Error responses (JSON formatting or validation failures) return `HTTP 400` with a body of the form `{"message": "..."}`.

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `POST` | `/api/games` | Add a new game | `201` |
| `PUT` | `/api/games/{id}` | Update an existing game | `200` |
| `GET` | `/api/games` | List all games | `200` |
| `GET` | `/api/games/{id}` | Get a game by id | `200` |
| `PATCH` | `/api/games/{id}/archive` | Archive a game by id | `200` |
| `DELETE` | `/api/games/{id}` | Delete a game and its gameboard by id | `200` |
| `POST` | `/api/games/{id}/next-move` | Have the AI player make its move | `200` |
| `POST` | `/api/games/{gameId}/board` | Add a gameboard to a game | `201` |
| `PUT` | `/api/games/{gameId}/board` | Update a game's gameboard | `200` |
| `GET` | `/api/games/{gameId}/board` | Get a game's gameboard | `200` |

### Example request bodies

```jsonc
// POST /api/games  (a HUMAN vs AI game, AI at level A5)
{
  "gameType": "HUMAN_VS_AI",
  "player1Name": "Alice",
  "player2Name": "Robo",
  "player1Type": "HUMAN",
  "player2Type": "AI",
  "player2AiLevel": "A5"
}
```

```jsonc
// POST /api/games/1/board
{
  "board": "EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE"
}
```

When a player's type is `AI` the matching `playerNAiLevel` (`A1`-`A10`) is required; for a `HUMAN` player it must be omitted. The board string must be exactly 42 characters using only `E`, `R` or `Y`.

### AI difficulty levels

The AI player (`POST /api/games/{id}/next-move`) runs a minimax engine with alpha-beta pruning, iterative deepening (searching progressively deeper within a time budget), an opening book for the first few moves, and an `A1`-`A10` difficulty scale:

| Level | Max depth | Time budget | Mistake rate |
| --- |-----------| --- | --- |
| `A1` | 1         | 50 ms | 60% |
| `A2` | 2         | 100 ms | 40% |
| `A3` | 3         | 200 ms | 25% |
| `A4` | 4         | 400 ms | 15% |
| `A5` | 6         | 800 ms | 8% |
| `A6` | 8         | 1.5 s | 4% |
| `A7` | 10        | 2.5 s | 2% |
| `A8` | 13        | 3.5 s | 1% |
| `A9` | 16        | 4 s | 0.5% |
| `A10` | 20        | 5 s | 0% |

At every level the engine always takes an immediate winning move and always blocks an immediate opponent win; weaker levels simply search less deeply and, with their mistake rate, pick a random one of the top 3 candidate columns instead of the single best move. Higher levels search deeper (up to the time budget) and make no random mistakes.

A `next-move` call returns the chosen column (1-7), the updated board, whose turn is next, and the game state:

```jsonc
// POST /api/games/1/next-move
{
  "gameId": 1,
  "column": 4,
  "board": "EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEER",
  "currentTurn": 2,
  "winner": null,
  "status": "IN_PROGRESS",
  "moveNumber": 1
}
```

The call returns `400` if it is not an AI player's turn, the game is not `IN_PROGRESS`, no gameboard exists, or the board state does not match the current turn.

### Swagger UI

The API is documented with springdoc-openapi:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Docker

A `Dockerfile` is included. It builds an image from the Eclipse Temurin OpenJDK 26 runtime, copies the boot JAR, exposes port 8080, and runs the application:

```bash
# Build the jar first
./gradlew bootJar

# Build the image
docker build -t connect4backend .

# Run it (with your PostgreSQL on the host at localhost:5432)
docker run -p 8080:8080 connect4backend
```

> **Container networking:** inside a container, `localhost` is the container itself, not your host machine. The default `spring.datasource.url` points at `jdbc:postgresql://localhost:5432/connect4`, so to reach a database running on your host from a standalone `docker run`, override the URL with `host.docker.internal` (Docker Desktop) or `--network host`:

```bash
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/connect4 \
  -e DB_USERNAME=connect4 \
  -e DB_PASSWORD=connect4 \
  connect4backend
```

An image built this way expects to reach PostgreSQL at `localhost`, so for a full stack (application + database together) use the included `docker-compose.yml`.

### Docker Compose (application + database)

The `docker-compose.yml` starts two services:

- **`db`** - a PostgreSQL 16 container named `connect4-db`, preconfigured with the `connect4` database and matching `connect4`/`connect4` credentials, exposing port 5432. Its data is persisted in a named volume `db-data`.
- **`app`** - the Connect4Backend application, built from the local `Dockerfile`, exposing port 8080. It only starts after the database reports healthy, and connects to the `db` service via an internally resolved hostname instead of `localhost`.

> **Note:** the database URL/host is overridden at runtime with `DB_URL=jdbc:postgresql://db:5432/connect4` so the app talks to the compose database.

```bash
# Build the jar first (the Dockerfile copies it into the image)
./gradlew bootJar

# Build and start the database + application
docker compose up -d

# Verify the application is up
# GET http://localhost:8080/ should return a welcome message

# View logs
docker compose logs -f app

# Stop everything (containers only; the DB volume is preserved)
docker compose down

# Stop and delete the persisted database data too
docker compose down -v
```
