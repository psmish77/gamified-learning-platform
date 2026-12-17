# 🎓 Gamified Learning Platform

> Smart India Hackathon (SIH) project — rebuilt as a clean, working **Java / Spring Boot REST API backend** with quizzes, points, badges, progress tracking and a leaderboard.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen) ![MySQL](https://img.shields.io/badge/MySQL-8-blue) ![JWT](https://img.shields.io/badge/Auth-JWT-purple) ![Tests](https://img.shields.io/badge/tests-passing-success)

## ✨ Implemented

- 🔐 JWT authentication, BCrypt passwords, role-based access (`ADMIN` / `LEARNER`)
- 📚 Learning modules (admin creates, learners browse)
- ❓ Quizzes with multi-option questions and per-question points (correct answers never exposed in quiz listings)
- 🏆 Automatic scoring, total-points tracking and badge awarding on submission
- 🥇 Leaderboard ranked by total points
- 📈 Learner progress endpoint (points, attempts, earned badges)
- ✅ DTO validation, global exception handling, layered controller → service → repository design
- 🗄️ MySQL profile for real runs, embedded H2 for instant demo/tests

## 🧭 Roadmap (not yet implemented)

- Frontend / mobile client, streaks & daily challenges, module completion certificates, Firebase sync from the original SIH prototype

## 🚀 Run

```bash
./mvnw spring-boot:run                      # H2 demo mode, zero setup
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql   # MySQL (DB_URL/DB_USER/DB_PASS env)
./mvnw test                                 # full flow test: auth → module → quiz → score → badge → leaderboard
```

## 🔌 API

| Method | Endpoint | Role | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` · `/api/auth/login` | public | Get JWT |
| GET/POST | `/api/modules` | any / ADMIN | List / create modules |
| GET/POST | `/api/quizzes` | any / ADMIN | List (no answers) / create quizzes |
| POST | `/api/quizzes/{id}/submit` | learner | Submit answers → score, points, new badges |
| GET/POST | `/api/badges` | any / ADMIN | List / create badges |
| GET | `/api/leaderboard` | any | Ranked points |
| GET | `/api/me/progress` | learner | My points, attempts, badges |

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"name":"Piyush","email":"p@test.dev","password":"secret1","role":"LEARNER"}' | jq -r .token)
curl localhost:8080/api/leaderboard -H "Authorization: Bearer $TOKEN"
```

## 👤 Author

**Piyush Mishra** — final-year B.Tech CSE (2027), Nagpur · [GitHub](https://github.com/psmish77) · [LinkedIn](https://www.linkedin.com/in/piyush-mishra-a4212b2a5) · [Portfolio](https://psmish77.github.io/Portfolio/)
