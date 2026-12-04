# LaroGramatika

**A MATATAG-Aligned Game-Based Supplementary Platform for Grade 3 Filipino Sentence Construction and Text Marker Skills**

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
| 1. Account | Create an account (nickname, password, avatar), sign in, lockout after 5 failed tries, optional parent email (verified by link) for password reset, account settings |
| 2. Islands and levels | 4 islands (one per grading period), 11 levels, building toward the tambalang pangungusap: Bahagi (simuno at panaguri) → Sugnay → Pananda → Tambalan (building compound sentences, ending with a short paragraph); levels unlock in order and an island unlocks when every level of the previous island is cleared; short lesson screens and a worked example before each level |
| 3. Maze-chase | Phaser game: walk to the chunk that answers the question while slow chasers roam; lives start at 3, +1 per correct item (max 5); touching a chaser costs a life; at 0 the item restarts |
| 4. Construction | Drag-and-drop (or tap-to-place) compound sentences and short paragraphs with automatic punctuation. The final challenge (Huling Hamon) is the measurable goal: in 7 steps the learner builds sugnay from panaguri and simuno, joins them with a pangatnig into tambalang pangungusap, then arranges those into a talata with pananda |
| 5. Feedback and help | Feedback on every answer explaining the mistake, 2 hints per item, automatic scaffold on the 3rd wrong try, answer shown on the 5th |
| 6. Rewards | 0–3 stars per level (first-try accuracy, help used), best stars kept, 10 badges that unlock avatar items |

Answer keys never leave the server; the browser only sends what the learner chose. Every attempt and help event is stored in `attempt` and `item_event` for the research team.

## Tech stack

- **Front end:** React 18 + Vite, React Router, Axios, Phaser 3 (maze), dnd-kit (drag-and-drop)
- **Back end:** Spring Boot 3.3 (Java 17), Spring Security + JWT, BCrypt, Spring Data JPA, Spring Mail
- **Database:** PostgreSQL on Supabase

## Folder structure

```
larogramatika/
├── database/
│   ├── schema.sql            # 18 tables
│   ├── seed.sql              # settings, islands, levels, 59 items, hints, badges (generated)
│   ├── migrations/           # changes for a database that already has data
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
        ├── game/maze/        # Phaser maze scene
        ├── game/build/       # drag-and-drop builder
        ├── api/ auth/ components/ styles/
```

## Setup

### 1. Database (Supabase)

1. Create a Supabase project.
2. Open **SQL Editor**, paste and run `database/schema.sql`, then `database/seed.sql`.
3. In **Project Settings → Database**, copy the host, port, and password for the JDBC URL.

To change level content, edit `database/tools/generate_seed.py`, run `python database/tools/generate_seed.py`, and re-run the seed on a fresh database. For a database that already has learners, run the files in `database/migrations/` instead (in order) so progress is kept.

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
mvn test                   # unit tests
```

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

## API overview

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/auth/nicknames/{nickname}/availability` | Check nickname, get suggestions |
| POST | `/api/auth/register` · `/api/auth/login` | Create account / sign in (returns JWT) |
| POST | `/api/auth/password-reset/request` · `/confirm` | Reset via parent email |
| GET/PUT/DELETE | `/api/account`, `/api/account/email`, `/password`, `/avatar` | Account settings |
| POST | `/api/account/email/verify` | Verify parent email |
| GET | `/api/map` · `/api/islands/{id}/levels` | Island map and level path |
| GET | `/api/levels/{id}/intro` | Lesson screens and worked example |
| POST | `/api/levels/{id}/sessions` | Start or resume a level |
| POST | `/api/sessions/{id}/attempts` | Submit an answer, get feedback |
| POST | `/api/sessions/{id}/events` | Log chaser contact (lives) |
| POST | `/api/sessions/{id}/items/{itemId}/hints` | Next hint |
| GET | `/api/sessions/{id}/results` | Stars, accuracy, new badges |
| GET/PUT | `/api/avatar`, `/api/avatar/items/{itemId}` | Avatar items |
| GET | `/api/badges` | Badge collection |

## Research data export

The research team exports data from Supabase (**Table Editor → Export to CSV** or SQL Editor). Useful tables: `attempt` (every answer, correctness, error code, time), `item_event` (hints, scaffolds, reveals, chaser contacts), `level_session` (accuracy and stars per play), `level_progress`. Learners are identified only by nickname and a random ID.

## Known limitations

- Avatars, islands and avatar items use emoji as placeholder art.
- The Filipino items, hints and feedback messages in `seed.sql` are drafts and still need review by a Grade 3 Filipino teacher.
- The English help ("Translate" button) in `frontend/src/i18n/en.json` is a draft and still needs review. It is keyed by the exact Filipino text, so when you change a lesson, prompt, hint or feedback message in `generate_seed.py`, update its entry in `en.json` too (text with no entry simply shows no Translate button). Answer choices and game sentences are never translated, so English can't give the answer away.
