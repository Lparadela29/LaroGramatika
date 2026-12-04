-- LaroGramatika database schema (PostgreSQL / Supabase)
-- Run this first in the Supabase SQL Editor, then run seed.sql.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ---------- Learner accounts (Module 1) ----------
CREATE TABLE learner (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nickname            VARCHAR(15)  NOT NULL,
    password_hash       VARCHAR(100) NOT NULL,
    avatar_code         VARCHAR(30)  NOT NULL,
    parent_email        VARCHAR(254),
    email_verified      BOOLEAN      NOT NULL DEFAULT FALSE,
    failed_login_count  INT          NOT NULL DEFAULT 0,
    locked_until        TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    last_active_at      TIMESTAMP
);
CREATE UNIQUE INDEX ux_learner_nickname ON learner (LOWER(nickname));

CREATE TABLE email_token (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learner_id  UUID         NOT NULL REFERENCES learner(id) ON DELETE CASCADE,
    token_hash  VARCHAR(100) NOT NULL UNIQUE,
    type        VARCHAR(10)  NOT NULL CHECK (type IN ('VERIFY', 'RESET')),
    expires_at  TIMESTAMP    NOT NULL,
    used_at     TIMESTAMP,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ---------- Content (seeded by the System Administrator) ----------
CREATE TABLE island (
    id              INT PRIMARY KEY,
    number          INT         NOT NULL UNIQUE CHECK (number BETWEEN 1 AND 4),
    name            VARCHAR(50) NOT NULL,
    grading_period  VARCHAR(20) NOT NULL
);

CREATE TABLE level (
    id                 INT PRIMARY KEY,
    island_id          INT          NOT NULL REFERENCES island(id),
    order_no           INT          NOT NULL,
    title              VARCHAR(60)  NOT NULL,
    activity_type      VARCHAR(20)  NOT NULL,
    competency         VARCHAR(100) NOT NULL,
    items_per_session  INT          NOT NULL,
    intro_text         TEXT         NOT NULL,
    worked_example     JSONB        NOT NULL,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (island_id, order_no)
);

CREATE TABLE error_code (
    code           VARCHAR(40) PRIMARY KEY,
    activity_type  VARCHAR(20) NOT NULL,
    message        TEXT        NOT NULL,
    is_general     BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE item (
    id         INT PRIMARY KEY,
    level_id   INT         NOT NULL REFERENCES level(id),
    item_type  VARCHAR(20) NOT NULL,
    prompt     TEXT        NOT NULL,
    content    JSONB       NOT NULL DEFAULT '{}'::jsonb,
    is_active  BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE item_piece (
    id          INT PRIMARY KEY,
    item_id     INT          NOT NULL REFERENCES item(id),
    text        VARCHAR(200) NOT NULL,
    role        VARCHAR(10)  NOT NULL CHECK (role IN ('CHUNK', 'CLAUSE', 'MARKER', 'SENTENCE')),
    label       VARCHAR(30),
    error_code  VARCHAR(40)  REFERENCES error_code(code)
);

CREATE TABLE accepted_answer (
    id           INT PRIMARY KEY,
    item_id      INT   NOT NULL REFERENCES item(id),
    arrangement  JSONB NOT NULL,
    explanation  TEXT  NOT NULL
);

CREATE TABLE hint (
    id          INT PRIMARY KEY,
    item_id     INT  NOT NULL REFERENCES item(id),
    hint_level  INT  NOT NULL CHECK (hint_level IN (1, 2)),
    text        TEXT NOT NULL,
    UNIQUE (item_id, hint_level)
);

-- ---------- Play sessions and logging (Modules 2–5) ----------
CREATE TABLE level_session (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learner_id              UUID        NOT NULL REFERENCES learner(id) ON DELETE CASCADE,
    level_id                INT         NOT NULL REFERENCES level(id),
    item_ids                JSONB       NOT NULL,
    current_index           INT         NOT NULL DEFAULT 0,
    lives                   INT         NOT NULL DEFAULT 3,
    status                  VARCHAR(12) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'COMPLETED')),
    first_attempt_accuracy  NUMERIC(5,2),
    stars                   INT,
    started_at              TIMESTAMP   NOT NULL DEFAULT NOW(),
    ended_at                TIMESTAMP
);
CREATE INDEX ix_session_learner_level ON level_session (learner_id, level_id, status);

CREATE TABLE attempt (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id     UUID      NOT NULL REFERENCES level_session(id) ON DELETE CASCADE,
    item_id        INT       NOT NULL REFERENCES item(id),
    attempt_no     INT       NOT NULL,
    response       JSONB     NOT NULL,
    is_correct     BOOLEAN   NOT NULL,
    error_code     VARCHAR(40) REFERENCES error_code(code),
    time_spent_ms  INT       NOT NULL DEFAULT 0,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX ix_attempt_session_item ON attempt (session_id, item_id);

CREATE TABLE item_event (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id   UUID        NOT NULL REFERENCES level_session(id) ON DELETE CASCADE,
    item_id      INT         NOT NULL REFERENCES item(id),
    type         VARCHAR(20) NOT NULL CHECK (type IN ('HINT_1', 'HINT_2', 'SCAFFOLD', 'REVEAL', 'CHASER_CONTACT', 'LIVES_OUT')),
    lives_after  INT,
    created_at   TIMESTAMP   NOT NULL DEFAULT NOW()
);
CREATE INDEX ix_event_session_item ON item_event (session_id, item_id);

CREATE TABLE level_progress (
    learner_id     UUID      NOT NULL REFERENCES learner(id) ON DELETE CASCADE,
    level_id       INT       NOT NULL REFERENCES level(id),
    best_stars     INT       NOT NULL DEFAULT 0,
    cleared        BOOLEAN   NOT NULL DEFAULT FALSE,
    cleared_at     TIMESTAMP,
    last_item_ids  JSONB     NOT NULL DEFAULT '[]'::jsonb,
    PRIMARY KEY (learner_id, level_id)
);

-- ---------- Rewards (Module 6) ----------
CREATE TABLE avatar_item (
    id         INT PRIMARY KEY,
    code       VARCHAR(30)  NOT NULL UNIQUE,
    name       VARCHAR(50)  NOT NULL,
    slot       VARCHAR(10)  NOT NULL CHECK (slot IN ('HAT', 'FACE', 'BACK')),
    image_url  VARCHAR(200) NOT NULL
);

CREATE TABLE badge (
    id              INT PRIMARY KEY,
    code            VARCHAR(30)  NOT NULL UNIQUE,
    name            VARCHAR(50)  NOT NULL,
    criteria_text   VARCHAR(200) NOT NULL,
    criteria_rule   JSONB        NOT NULL,
    avatar_item_id  INT          NOT NULL UNIQUE REFERENCES avatar_item(id)
);

CREATE TABLE learner_badge (
    learner_id  UUID      NOT NULL REFERENCES learner(id) ON DELETE CASCADE,
    badge_id    INT       NOT NULL REFERENCES badge(id),
    earned_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (learner_id, badge_id)
);

CREATE TABLE learner_avatar_item (
    learner_id      UUID    NOT NULL REFERENCES learner(id) ON DELETE CASCADE,
    avatar_item_id  INT     NOT NULL REFERENCES avatar_item(id),
    equipped        BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (learner_id, avatar_item_id)
);

-- ---------- Configurable settings (NFR-M2) ----------
CREATE TABLE system_setting (
    key          VARCHAR(50) PRIMARY KEY,
    value        VARCHAR(100) NOT NULL,
    description  VARCHAR(200)
);
