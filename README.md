# LaroGramatika (MVP)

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

LaroGramatika is a web app where Grade 3 learners (ages 8–9) practice Filipino sentence structure (*simuno at panaguri*, *sugnay*, *tambalang pangungusap*, *pangatnig*, and *pananda*) through a maze-chase game and drag-and-drop sentence and paragraph building. It is learner-only: there is no teacher account.

This branch (`mvp`) contains exactly the seven MVP core features checked this semester.

## MVP features

| # | Feature | What it does |
|---|---|---|
| 1 | Learner accounts | Create an account with a unique nickname (3–15 letters or numbers), a password (at least 6 characters, typed twice) and one of 12 animal avatars. Sign in and sign out. In Settings, add an optional parent email, verified by an emailed link valid for 24 hours. Forgot password sends a reset link only to a verified parent email (single use, valid 30 minutes). |
| 2 | Mission map and island progression | 4 islands, one per grading period; every learner starts on Isla 1. Levels inside an island unlock in order; a level is cleared at 70% or more first-attempt accuracy; the next island unlocks when every level of the current one is cleared. Unlocking is checked on the server too. |
| 3 | Maze-chase identification (Phaser) | The learner reads the prompt and steers a character with the arrow keys or on-screen buttons to collect the correct word or phrase chunk (3–5 chunks per item, distractors from the same sentence) while slow ghost chasers roam. Levels: Hanapin ang Bahagi, Hanapin ang Sugnay, Hanapin ang Tambalan (I–II) and Detektib ng Pananda I–IV. |
| 4 | Drag-and-drop construction (dnd-kit) | Buuin ang Tambalan: drag two clauses and a marker (*at, pero, o, kaya*) into the workspace. Isla 3 is guided (first clause already placed, plus a hint); Isla 4 gives no help. The final level builds a short paragraph with *Una / Pagkatapos / Sa wakas*, fills the missing *pangatnig* and leaves out one off-topic sentence. |
| 5 | Feedback and hint engine | Rule-based, on the server: one evaluator per activity type compares the answer with predefined answer keys, which are never sent to the browser. A wrong answer is explained by Kuwago the owl with the matching error code's message, and the learner retries. Up to 2 hints per item come from the hint table. |
| 6 | Gamification and rewards | 0–3 stars per level: below 70% = 0 (not cleared), 70% or more = 1, 85% or more = 2, 85% or more with no hints = 3. Lives never affect stars; the best stars are kept. Badges unlock avatar items; one item per slot (hat, face, back) can be worn. Maze lives start at 3 (max 5): −1 when a ghost catches you, +1 per correct answer, and at 0 only the current item restarts with 3 lives. No leaderboards, no game over. |
| 7 | Learner progress logging | Every answer is stored in `attempt` (attempt number, correct or not, error code, time on the item). Hints, ghost contacts and lives running out are stored in `item_event`. Each finished level stores first-attempt accuracy and stars in `level_session`. The research team exports these from Supabase. |

Security basics: passwords are hashed with BCrypt, requests carry a JWT, answer keys stay on the server, and learners can only use their own sessions.

## Tech stack

- **Front end:** React 18 + Vite, React Router, Axios, Phaser 3 (maze), dnd-kit (drag-and-drop)
- **Back end:** Spring Boot 3.3 (Java 17 target; builds and tests on JDK 17–24), Spring Security + JWT, BCrypt, Spring Data JPA, Spring Mail
- **Database:** PostgreSQL on Supabase

## Folder structure

```
larogramatika/
├── database/
│   ├── schema.sql            # 18 tables
│   ├── seed.sql              # settings, islands, levels, 59 items, hints, badges (generated)
│   └── tools/generate_seed.py
├── backend/                  # Spring Boot API
│   └── src/main/java/com/larogramatika/
│       ├── auth/  account/   # 1 Accounts
│       ├── map/   level/     # 2 Map and progression, starting a level
│       ├── attempt/          # 3–5 Evaluators, feedback, hints, lives
│       ├── reward/           # 6 Stars, badges, avatar items
│       ├── domain/ repository/ security/ config/ settings/ common/
└── frontend/                 # React app
    └── src/
        ├── pages/            # one file per screen
        ├── game/maze/        # Phaser maze scene
        ├── game/build/       # drag-and-drop builder
        ├── assets/art/       # SVG art set (logo, owl, avatars, items, islands, badges, icons, sprites)
        ├── components/Art.jsx  # <Logo/>, <Mascot/>, <Avatar/>, <IslandArt/>, <BadgeIcon/>, <ActivityIcon/>
        ├── api/ auth/ components/ styles/
```

## Setup

### 1. Database (Supabase)

1. Create a Supabase project.
2. Open **SQL Editor**, paste and run `database/schema.sql`, then `database/seed.sql`.
3. In **Project Settings → Database**, copy the host, port, user and password for the JDBC URL.

To change level content, edit `database/tools/generate_seed.py`, run `py database/tools/generate_seed.py` (or `python …`), and run the new `seed.sql` on a fresh database.

### 2. Back end

Requirements: JDK 17 or newer (tested on 24) and Maven (or IntelliJ IDEA, which includes Maven).

Copy `backend/.env.example` to `backend/.env` and fill in the values. `backend/.env` is ignored by git; never commit real passwords. Spring Boot does not read `.env` by itself, so pass the values as environment variables: in IntelliJ, **Run → Edit Configurations → Environment variables**, or in PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://<host>:5432/postgres?sslmode=require"
$env:DB_USERNAME="postgres.<project-ref>"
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

Check that it is running: `http://localhost:8080/api/health`.

**Email:** if `MAIL_HOST` is empty, verification and reset links are printed in the back-end console instead of being emailed, which is handy for testing. For real email, use Gmail SMTP (`smtp.gmail.com`, port 587) with an App Password.

### 3. Front end

Requirements: Node.js 18+.

```bash
cd frontend
cp .env.example .env       # VITE_API_URL=http://localhost:8080
npm install
npm run dev                # http://localhost:5173
npm run build              # production build in dist/
```

## API overview

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/auth/nicknames/{nickname}/availability` | Is the nickname free? |
| POST | `/api/auth/register` · `/api/auth/login` · `/api/auth/logout` | Create account / sign in (returns a JWT) / sign out |
| POST | `/api/auth/password-reset/request` · `/confirm` | Reset through the verified parent email |
| GET · PUT | `/api/account` · `/api/account/email` | Account, add parent email |
| POST | `/api/account/email/verify` | Verify parent email (link from the email) |
| GET | `/api/map` · `/api/islands/{id}/levels` | Island map and level path |
| POST | `/api/levels/{id}/sessions` | Start a level (always a fresh session) |
| POST | `/api/sessions/{id}/attempts` | Submit an answer, get feedback |
| POST | `/api/sessions/{id}/events` | Log a ghost contact (lives) |
| POST | `/api/sessions/{id}/items/{itemId}/hints` | Next hint (max 2) |
| GET | `/api/sessions/{id}/results` | Stars, accuracy, new badges |
| GET · PUT | `/api/avatar` · `/api/avatar/items/{itemId}` | Avatar items, equip / unequip |
| GET | `/api/badges` | Badge collection |

## Research data export

Export from Supabase (**Table Editor → Export to CSV**, or SQL Editor). Useful tables:

- `attempt`: every answer, with attempt number, correctness, error code and time on the item.
- `item_event`: hints, ghost contacts and lives running out.
- `level_session`: first-attempt accuracy and stars per play.
- `level_progress`: best stars and cleared status per level.

Learners are identified only by nickname and a random ID. A level that was started but not finished stays `ACTIVE` with no end time.

## Known limitations

- Each maze level has 6 items and each sentence-building level has 4, although a session is set to show up to 10. More items need to be written by the team (and reviewed by a Grade 3 Filipino teacher) in `generate_seed.py`.
- The Filipino items, hints and feedback messages are drafts and still need review by a Grade 3 Filipino teacher.
