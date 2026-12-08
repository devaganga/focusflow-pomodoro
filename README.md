# FocusFlow — Productivity Tracker

A full-stack pomodoro + task + goal tracker. Pick a task, run a 25-minute focus session, and the app logs it, counts your pomodoros, and computes streaks and weekly stats.

## Stack

- **Backend:** Java 17, Spring Boot 3, Spring Data JPA, Bean Validation, H2 (dev) / MySQL (prod profile), Lombok
- **Frontend:** React 18, Vite, lucide-react
- **Tests:** JUnit 5 + MockMvc

## Run

```bash
# terminal 1 — API on :8080 (H2 in-memory, zero setup)
cd backend && mvn spring-boot:run

# terminal 2 — UI on :5173 (proxies /api → :8080)
cd frontend && npm install && npm run dev
```

MySQL: `mvn spring-boot:run -Dspring-boot.run.profiles=mysql` (edit credentials in `application.yml`).

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET/POST | `/api/tasks` | List / create tasks (`?status=TODO|IN_PROGRESS|DONE`) |
| PUT/DELETE | `/api/tasks/{id}` | Update / delete |
| PATCH | `/api/tasks/{id}/status?status=…` | Quick status flip |
| GET/POST | `/api/sessions` | List / log pomodoro sessions (minutes computed server-side; FOCUS sessions increment task counter) |
| GET/POST/PATCH/DELETE | `/api/goals` | Focus goals CRUD + toggle |
| GET | `/api/stats` | Today/week focus minutes, sessions, streak, last-7-days series |
| GET | `/h2-console` | H2 web console (jdbc:h2:mem:focusflow) |

## Design notes

- Session duration is computed server-side from `startedAt`/`endedAt` — the client can't forge minutes.
- Streak logic: consecutive calendar days with ≥1 FOCUS session; today counts only once a session is logged.
- Frontend is stateless — all persistence lives in the API.
