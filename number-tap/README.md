
# Number Tap in Order

A minimal, production-ready MVP: HTML/CSS/JS frontend + Spring Boot backend (+ Docker/Nginx) for a timed skill game where players tap numbers in ascending order.

## Quick Start (Local, IntelliJ)

1. Open **IntelliJ IDEA** → **New** → **Project from Existing Sources** → select `backend/pom.xml` → Finish.
2. Run the Spring Boot app (class: `com.example.numbertap.NumberTapApplication`). It starts on `http://localhost:8080`.
3. Open `frontend/index.html` in your browser (or serve with any static server). The app will call the backend at `http://localhost:8080`.

Endpoints:
- `GET /api/game/new?gridSize=25` → issues a game (gameId, seed, startAt)
- `POST /api/score/submit` → submits a verified score
- `GET /api/leaderboard/top?limit=20` → top scores
- Swagger UI at `/swagger-ui.html`

## Fixing H2 dependency error

We use Spring Boot's dependency management via the **spring-boot-starter-parent**. If you still see
`Could not find artifact com.h2database:h2:pom:unknown`, ensure your Maven can reach `repo.maven.apache.org` and try **Invalidate Caches / Restart** in IntelliJ or run:

```
mvn -U -e dependency:purge-local-repository
mvn clean package
```

(Also check corporate proxy settings if applicable.)

## Docker (optional)

Build jar:
```
cd backend
mvn -DskipTests package
```

Compose:
```
cd ../deploy
docker compose up --build -d
```

Then browse to the server's IP (port 80).

## Project Structure

```
number-tap/
├─ backend/                  # Spring Boot 3 (Java 21)
├─ frontend/                 # Static HTML/CSS/JS
└─ deploy/                   # Nginx proxy + Docker Compose
```

## License
MIT
