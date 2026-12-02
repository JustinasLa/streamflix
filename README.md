# StreamFlix

Data Processing assignment (NHL Stenden, 2026-2027): a React app, a Spring Boot API and a MySQL database, all in Docker.

## Start

You only need Docker Desktop.

```bash
git clone https://github.com/JustinasLa/streamflix.git
cd streamflix
docker compose up --build
```

| What | Where |
|---|---|
| App | http://localhost:4100 |
| API | http://localhost:4101/v1/titles (add `-H "Accept: application/xml"` for XML) |
| Database | `localhost:4102`, database `streamflix`, user `streamflix_dev`, password `streamflix-dev` |
| Employee logins | Same database. Junior: `junior_employee` / `streamflix-junior-local`. Mid-level: `mid_employee` / `streamflix-mid-local`. Senior: `senior_employee` / `streamflix-senior-local` |

Stop with `docker compose down`. To reload the test data from scratch, run `docker compose down -v` and then start again.
If a port is already taken, set `STREAMFLIX_APP_PORT`, `STREAMFLIX_API_PORT` or `STREAMFLIX_DB_PORT` before you start.

## Employee roles

| Who can do what | Junior | Mid-level | Senior |
|---|---|---|---|
| Account status, profile details | ✓ | ✓ | ✓ |
| Profile preferences: view and change | denied | ✓ | ✓ |
| Activate or deactivate accounts | denied | ✓ | ✓ |
| Subscriptions, payments, invitations | denied | denied | ✓ |
| Full viewing history | denied | denied | ✓ |
| Change payment status, end a subscription | denied | denied | ✓ |
| Any table directly (password hashes, payments...) | denied | denied | denied |

## How it works

When StreamFlix starts with a fresh **MySQL** database, it runs setup scripts that add sample data. One script adds **The Clockwork Garden** as a film and links it to a minimum age of **9**. MySQL stores the film and the age rating in separate tables. A saved query called a **view** matches them and gives the application one result with the title, type, and minimum age.

When you open the page, **React** asks for the catalogue. **Nginx** forwards that request to **Spring Boot**. Spring Boot uses **JDBC** to run the MySQL query and gets back the film’s name, its type (`FILM`), and its minimum age (`9`). Spring Boot sends those values back to React as **JSON**, a format the browser can read.

React puts the three values into a line on the page. It adds `age` before the number and `+` after it, so `9` becomes `age 9+`. The result is **The Clockwork Garden (FILM, age 9+)**.
