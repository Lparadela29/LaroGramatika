# Suggested commit plan

The instructor checks for **meaningful commits**, so push the project in small steps instead of one big upload.
Each member should commit their own part from their own GitHub account.

Before the first push:
1. One member creates the repository on GitHub (private is fine).
2. **Settings → Collaborators → Add people → `rlaviste@gmail.com`** (the instructor) and every team member.
3. Make sure `.gitignore` is in the first commit so `.env`, `node_modules/` and `target/` are never uploaded.

| # | Who | Files | Commit message |
|---|---|---|---|
| 1 | Leader | `README.md`, `.gitignore`, `docs/` | `docs: add README and project structure` |
| 2 | Database owner | `database/schema.sql` | `feat(db): add database schema (18 tables)` |
| 3 | Database owner | `database/tools/`, `database/seed.sql` | `feat(db): add seed generator and level content` |
| 4 | Back-end member | `backend/pom.xml`, `application.properties`, `.env.example`, `LaroGramatikaApplication.java`, `config/`, `common/`, `settings/` | `chore(backend): set up Spring Boot project` |
| 5 | Back-end member | `domain/`, `repository/` | `feat(backend): add JPA entities and repositories` |
| 6 | Back-end member | `security/`, `auth/` | `feat(auth): register, sign in, lockout and JWT` |
| 7 | Back-end member | `account/`, `auth/PasswordReset*` | `feat(account): parent email verification and password reset` |
| 8 | Back-end member | `map/`, `level/` | `feat(levels): island map, unlocking and level sessions` |
| 9 | Back-end member | `attempt/` | `feat(feedback): answer evaluators, feedback, hints, scaffold and lives` |
| 10 | Back-end member | `reward/`, `src/test/` | `feat(rewards): stars, badges, avatar items + unit tests` |
| 11 | Front-end member | `frontend/package*.json`, `vite.config.js`, `index.html`, `src/main.jsx`, `src/App.jsx`, `src/api/`, `src/auth/`, `src/styles/` | `chore(frontend): set up React app, routing and API client` |
| 12 | Front-end member | `src/components/`, account pages | `feat(frontend): account pages and settings` |
| 13 | Front-end member | map, level path, intro pages | `feat(frontend): island map, level path and lesson screens` |
| 14 | Front-end member | `src/game/maze/`, `PlayPage.jsx` | `feat(game): Phaser maze-chase with lives and feedback` |
| 15 | Front-end member | `src/game/build/` | `feat(game): drag-and-drop sentence and paragraph builder` |
| 16 | Front-end member | results, avatar, badge pages | `feat(frontend): results, avatar and badge screens` |

Example for one step (Git Bash or PowerShell):

```bash
git add database/schema.sql
git commit -m "feat(db): add database schema (18 tables)"
git push
```

After this, keep committing each fix separately (e.g. `fix(maze): chaser passes through walls`).
