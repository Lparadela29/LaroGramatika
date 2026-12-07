# LaroGramatika

**A MATATAG-Aligned Game-Based Supplementary Platform for Developing Compound Sentence Construction Skills of Grade 3 Filipino Learners **

IT332 Capstone — Team 2627-sem1-it332-12, Cebu Institute of Technology – University
Adviser: Engr. Ralph P. Laviste

| Member | Role |
|---|---|
| Lawrence Anthony Paradela | |
| Edward Espanol | |
| James Arthur Inosanto | |
| Nikolai Javier Jr. | |
| Von Soriano | |

LaroGramatika is a web app where Grade 3 learners practice Filipino sentence structure (*simuno at panaguri*, *sugnay*, *tambalang pangungusap*, *pangatnig*, and *pananda*) through a maze-chase game and drag-and-drop sentence and paragraph building. It is learner-only: there is no teacher account.

## Features

| Module | What it does |
|---|---|
| 1. Account | Create an account in 3 steps (nickname with suggestions if taken, password of at least 6 characters, one of 12 animal avatars); sign in with nickname and password; 5-minute lock after 5 failed tries; sign-out after 20 minutes idle; optional parent email (verified by a 24-hour link) used for a single-use, 30-minute password reset link; account settings |
| 2. Islands and levels | 4 islands, each labeled by grading period, with 9 levels that build toward the tambalang pangungusap (see the table below). Levels unlock in order; an island unlocks when every level of the previous island is cleared. Short lesson screens and a worked example come before each level ("Laktawan" skips them on replay) |
| 3. Maze-chase | Phaser game: read the prompt, tap "Handa na!", then move (swipe, on-screen arrows, or arrow/W/A/S/D keys) to the chunk that answers the question while 2 slow chasers roam. 3 lives per level, never refilled; a wrong answer or touching a chaser costs a life; at 0 lives the attempt ends with 0 stars and the level restarts from the first item |
| 4. Construction | Drag-and-drop or tap-to-place with automatic capitalization and punctuation. Buuin ang Tambalan pre-places one clause and shows a hint; Buuin ang Tambalan II gives less guidance. The Huling Hamon is one story in 7 steps: build two sugnay from panaguri and simuno, join them with a pangatnig (three times), then arrange the three tambalang pangungusap into a talata (Simula, Gitna, Wakas), leaving out an off-topic sentence |
| 5. Feedback and help | Every wrong answer gets an explanation of the mistake from the owl guide; 2 hints per item; automatic scaffold (wrong choices removed) on the 3rd wrong try and the answer shown on the 5th — in maze levels only hints are reachable, because the 3rd wrong answer uses up the last life. Lessons, hints and feedback have an optional English "Translate" button |
| 6. Rewards | 0–3 stars per level from the level score = correct ÷ (correct + wrong answers + chaser contacts): 70% = 1 star (cleared), 85% = 2, 100% with no hints, scaffolds or reveals = 3; best stars kept; 10 badges, each unlocking an avatar item (hat, face or back slot) |

| Island | Grading period | Levels |
|---|---|---|
| Isla 1 – Isla ng Bahagi | Unang Markahan | Hanapin ang Bahagi |
| Isla 2 – Isla ng Sugnay | Ikalawang Markahan | Hanapin ang Sugnay, Hanapin ang Tambalan |
| Isla 3 – Isla ng Pananda | Ikatlong Markahan | Detektib ng Pananda I, Detektib ng Pananda II |
| Isla 4 – Isla ng Tambalan | Ikaapat na Markahan | Buuin ang Tambalan, Hanapin ang Tambalan II, Buuin ang Tambalan II, Huling Hamon: Bumuo ng Talata |

Each maze level has 6 items (3 chunks each), each construction level has 4, and the Huling Hamon has 3 stories of 7 steps. Replays reshuffle the same items; the Huling Hamon prefers a story the learner did not play last time.

Answer keys never leave the server; the browser only sends what the learner chose. Progress is saved after every answer, so a refresh resumes at the next unanswered item. Every attempt and help event is stored in `attempt` and `item_event` for the research team.

## Tech stack

- **Front end:** React 18 + Vite, React Router, Axios, Phaser 3 (maze), dnd-kit (drag-and-drop). The sign-in token is kept in `sessionStorage`.
- **Back end:** Spring Boot 3.3 (Java 17), Spring Security + JWT (8-hour tokens), BCrypt, Spring Data JPA, Spring Mail
- **Database:** PostgreSQL on Supabase
- **Art:** original SVG drawings in `frontend/src/assets/art` (owl guide, 12 avatars, 10 avatar items, 4 islands, 10 badges)
- **Screen sizes:** sizes are in rem with a fluid base font size, so the app scales up on large monitors, TVs and projectors and stays the same on laptops, tablets and phones.

## Folder structure

```
larogramatika/
├── database/
│   ├── schema.sql            # 18 tables
│   ├── seed.sql              # settings, islands, levels, items, hints, badges (generated)
│   ├── migrations/           # 001–005, each with a rollback, for a database that already has data
│   └── tools/generate_seed.py
├── backend/                  # Spring Boot API
│   └── src/main/java/com/larogramatika/
│       ├── auth/  account/   # Module 1
│       ├── map/   level/     # Module 2
│       ├── attempt/          # Modules 3–5 (evaluators, feedback, hints, scaffold, lives)
│       ├── reward/           # Module 6 (stars, badges, avatar)
│       ├── domain/ repository/ security/ config/ settings/ common/
└── frontend/                 # React app
    └── src/
        ├── pages/            # one file per screen
        ├── game/maze/        # Phaser maze scene and layouts
        ├── game/build/       # drag-and-drop builder and slots
        ├── i18n/             # English help (en.json, translate.js)
        ├── assets/art/       # SVG art
        ├── api/ auth/ components/ styles/
```

## Setup

### 1. Database (Supabase)

1. Create a Supabase project.
2. Open **SQL Editor**, paste and run `database/schema.sql`, then `database/seed.sql`.
3. In **Project Settings → Database**, copy the host, port, and password for the JDBC URL.

To change level content, edit `database/tools/generate_seed.py`, run `python database/tools/generate_seed.py`, and re-run the seed on a fresh database. For a database that already has learners, run the files in `database/migrations/` instead (in order) so progress is kept. Levels and items that are no longer used are hidden with `is_active = FALSE`, not deleted, so old sessions and attempts stay valid.

### 2. Back end

Requirements: JDK 17 and Maven (or IntelliJ IDEA, which has Maven built in).

Set these environment variables (see `backend/.env.example`). In IntelliJ: **Run → Edit Configurations → Environment variables**. In PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="<password>"
$env:JWT_SECRET="<at least 32 random bytes, Base64>"
$env:FRONTEND_URL="http://localhost:5173"
```

Then:

```bash
cd backend
mvn spring-boot:run        # API on http://localhost:8080
mvn test                   # unit tests (evaluators and star rules)
```

Run the tests with JDK 17. On newer JDKs (for example Java 24) some tests fail because Mockito cannot mock classes there; the app itself still runs.

Check it is running: `http://localhost:8080/api/health`.

**Email:** if `MAIL_HOST` is empty, verification and reset links are printed in the back-end console instead of being emailed. This is useful for testing. For real email, use Gmail SMTP (`smtp.gmail.com`, port 587) with an App Password.

### 3. Front end

Requirements: Node.js 18+.

```bash
cd frontend
cp .env.example .env       # VITE_API_URL=http://localhost:8080
npm install
npm run dev                # http://localhost:5173
```

## Configurable settings

The values below live in the `system_setting` table and can be changed without code changes: mastery (70%) and two-star (85%) thresholds, chaser speed (650 ms per step), starting lives (3), scaffold and reveal attempts (3 and 5), hints per item (2), sign-in lockout (5 tries, 5 minutes), and verification and reset link validity (24 hours and 30 minutes). The `lives.max` row is left over from an earlier version in which lives could refill up to 5; the code no longer reads it.

## API overview

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/auth/nicknames/{nickname}/availability` | Check nickname, get suggestions |
| POST | `/api/auth/register` · `/api/auth/login` · `/api/auth/logout` | Create account / sign in (returns JWT) / sign out |
| POST | `/api/auth/password-reset/request` · `/confirm` | Reset via parent email |
| GET | `/api/account` | Account details |
| PUT/DELETE | `/api/account/email` | Add or remove parent email |
| POST | `/api/account/email/resend` · `/api/account/email/verify` | Resend or verify the email link |
| PUT | `/api/account/password` · `/api/account/avatar` | Change password or avatar |
| GET | `/api/map` · `/api/islands/{id}/levels` | Island map and level path |
| GET | `/api/levels/{id}/intro` | Lesson screens and worked example |
| POST | `/api/levels/{id}/sessions` | Start or resume a level |
| POST | `/api/sessions/{id}/attempts` | Submit an answer, get feedback |
| POST | `/api/sessions/{id}/events` | Log chaser contact (lives) |
| POST | `/api/sessions/{id}/items/{itemId}/hints` | Next hint |
| GET | `/api/sessions/{id}/results` | Stars, level score, new badges, unlocks |
| GET/PUT | `/api/avatar`, `/api/avatar/items/{itemId}` | Avatar items |
| GET | `/api/badges` | Badge collection |

## Research data export

The research team exports data from Supabase (**Table Editor → Export to CSV** or SQL Editor). Useful tables: `attempt` (every answer, correctness, error code, time), `item_event` (hints, scaffolds, reveals, chaser contacts, lives out), `level_session` (first-attempt accuracy and stars per play), `level_progress`. Learners are identified only by nickname and a random ID.

## Known limitations

- The Filipino items, hints and feedback messages in `seed.sql` are drafts and still need review by a Grade 3 Filipino teacher.
- The English help ("Translate" button) in `frontend/src/i18n/en.json` is a draft and still needs review. It is keyed by the exact Filipino text, so when you change a lesson, prompt, hint or feedback message in `generate_seed.py`, update its entry in `en.json` too (text with no entry simply shows no Translate button). Answer choices and game sentences are never translated, so English can't give the answer away.
- In maze levels the scaffold and answer reveal are never reached, because the third wrong answer uses up the last life.
- The item pool is small (6 or 4 items per level, 3 Huling Hamon stories), so learners see repeated items on replay.
