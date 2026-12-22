# Azercell Cup Platform

A competitive-programming training platform used to prepare students for the Azercell Cup, built with Spring Boot and plain Java (no Lombok — entities and DTOs use hand-written constructors, getters/setters, and `equals`/`hashCode`/`toString`).

## What it is

A judge-style learning platform: students work through topics ("Ay 1: Massivlər", "Qraflar", etc.), solve C++ problems, and get their submissions compiled and run automatically against sample I/O. Teachers can monitor student progress; admins manage the full problem/topic catalog and user accounts.

- **16 topics, ~680 problems**, seeded from the original dataset on first boot
- **Live C++ judging** — submissions are compiled with `g++` and run against sample input/output, with compile/runtime/time-limit error handling
- **JWT authentication**, three roles (`STUDENT` / `TEACHER` / `ADMIN`) with an admin-approval flow for teacher accounts
- **Admin panel API** for full topic/problem CRUD and user management

## Stack

| | |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1 (Web MVC, Security, Data JPA, Validation) |
| Database | PostgreSQL (H2 for tests), schema by Flyway |
| Auth | JWT (jjwt) + BCrypt |
| Build | Maven |

## Running it

```bash
cd backend
./mvnw spring-boot:run
```

Requires a local PostgreSQL database (`azcup`/`azcup` by default, see `backend/src/main/resources/application.yml`) and these environment variables for production use:

```bash
JWT_SECRET=<a real random value, e.g. openssl rand -hex 48>
ADMIN_EMAIL=<bootstrap admin email>
ADMIN_PASSWORD=<bootstrap admin password>
```

There are no default secrets. The Docker image sets `APP_PRODUCTION=true`, and the app then refuses to start without `JWT_SECRET` (or without `ADMIN_PASSWORD` while no admin exists yet). In a local run a missing `JWT_SECRET` is replaced by a random key, so everyone signs in again after a restart, and a missing `ADMIN_PASSWORD` by a random password printed once in the log when the first admin is created.

### Database schema

The schema is changed only by Flyway scripts in `backend/src/main/resources/db/migration`. To add or change an entity column, add a new `V<n>__name.sql`; never edit an existing one. `BackendApplicationTests` applies the scripts to a real PostgreSQL and compares the result with the entities, so a forgotten migration fails the build. A database created before Flyway (by `ddl-auto: update`) is marked as `V1` on the first start and gets only the later scripts.

Run the tests:

```bash
./mvnw test
```

Pushing to `main` deploys through `.github/workflows/deploy.yml`. It first runs the Node tests and `./mvnw test` (with a Postgres service for the context-load test); the deploy job only starts when they pass.

Permissions worth knowing: a contest can be managed only by the teacher who created it and by admins (contests created before this rule have no owner and stay open to every teacher); the "hidden test cases" panel on the topic pages is admin-only, matching `/api/admin/**`; a test in the Informatics section belongs to its author.

## Project layout

```
backend/          Spring Boot + Java API (entities, services, controllers, JWT security, JudgeService)
frontend-src/      Legacy static frontend pages (carried over unchanged)
tools/             Build scripts used to generate the static site / seed data
index.html         Legacy static landing page (carried over unchanged)
```

## Frontend build and the shared UI layer

`index.html` is the app shell. The pages in `frontend-src/*.html` (prep, week1-5, week7-16, algo, scheme, python, informatika) are built into
`backend/src/main/resources/static/pages/` and loaded into `srcdoc` iframes only when their tab is first opened. After editing anything under `frontend-src/` (or the shell), regenerate and copy it with:

```bash
node tools/build-index.js
node --test tools/*.test.js
```

The build also injects the shared design layer, so the page sources themselves stay untouched:

| File | What it is | Injected into |
|---|---|---|
| `frontend-src/ui-polish.css` | Fonts, tokens, base typography, focus rings, toast/dialog styles, shared component polish, reduced-motion rules | the shell and every iframe page |
| `frontend-src/ui-kit.js` | `AzcupUI`: `toast`, `confirm`, `prompt`, `secret`, `swap`, back-to-top button (replaces native `alert/confirm/prompt`) | the shell and every iframe page |
| `frontend-src/ui-shell.css` | Sidebar, sliding tab indicator, login/language screens, panels, page transitions | the shell only |
| `frontend-src/problem-tools.js` | Editor, drafts, sample runs for the problem pages | the shell (attaches to the week iframes) |
| `frontend-src/python-lessons/*.js` | The Python section's 85 lessons (original Azerbaijani text and code, each linking to the matching metanit.com lesson); merged into `python.html` at the `/* PY_LESSONS */` marker | `python.html` |

`tools/python-lessons.test.js` checks the lesson structure and runs every Python snippet through `ast.parse` (needs `python` on PATH, skipped otherwise).

The third language-screen card, "İnformatika" (DİM admission exam), opens `informatika.html` in its own full-screen `#dimApp` window, the same pattern as the Python section.
The section holds only tests. Teachers and admins create them in the page's "Test idarəsi" tab (form editor or pasted JSON); students solve published tests and get an instant, server-graded result with explanations. Admins skip the language screen, so they get an "İnformatika testləri" button in their sidebar. Its logo is `backend/src/main/resources/static/assets/dim-logo.svg`; the page states that the platform is not affiliated with the State Examination Centre, keep that notice.

Backend (`/api/quizzes`, `/api/quiz-attempts/**` for students, `/api/teacher/quizzes/**` for authors; tables `quiz`, `quiz_question`, `quiz_question_option`, `quiz_attempt`, `quiz_answer`, created by the Flyway migrations):
- Question types: `CHOICE` (2–6 options, one correct) and `NUMERIC` (typed answer; `12|12.0` accepts several spellings; comma/dot, spacing, trailing zeros and the Azerbaijani i/İ/ı/I difference are ignored). Written tasks are not supported.
- The answer key and explanations are never sent while a test is being solved, only in the result after submitting. Grading is done by `QuizGrader` on the server.
- A test with submitted attempts is locked: questions cannot be deleted and their type, option count and correct answer cannot change (text/explanation fixes and new questions are allowed). Such a test cannot be deleted, only unpublished.
- A time limit is enforced by the server clock: submitting more than 60 s after the deadline is accepted but marked late.
- Results: a teacher sees only students from their own groups, an admin sees everyone.
- Tests: `QuizGraderTest`, `QuizIntegrationTest`.

There are no ready-made tests: every test is created by a teacher or an admin in the "Test idarəsi" tab (form editor, or a pasted/chosen JSON file with one test or an array of tests) and lives only in the database. For one release 11 Python tests were seeded at startup from a file in this repository; because the repository is public their answer keys were readable by anyone, so the file, its generator and the loader were removed. The migration `V2` deletes those tests (with their attempts) from any database that still has them. Do not commit test content with answer keys to this repository.

Fonts (Inter and JetBrains Mono, SIL OFL 1.1) are self-hosted in `backend/src/main/resources/static/assets/fonts/`, with their licenses.
`StaticAssetsConfig` gives that folder a 30-day cache; Spring Security would otherwise send `no-store` for every font request.
The same class serves `index.html` (and `/`) with `Cache-Control: no-cache`: the browser keeps the page but revalidates it on every load and gets a body-less `304` when nothing changed, instead of downloading it again each time. A deploy changes the file's timestamp, so nobody is stuck on an old version. The section pages under `/pages/` get a 30-day cache: `index.html` requests them with a content hash (`?v=...`, written by the build script), so a changed page has a new address. `tools/pages.test.js` fails if the build was forgotten.
Note that `index.html` uses CRLF line endings on Windows; the build script keeps them.
