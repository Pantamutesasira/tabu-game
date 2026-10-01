-- Tabu-KI schema (Sprint 1a)
-- Requires MariaDB >= 11.8 (native UUID and JSON column types).

CREATE TABLE IF NOT EXISTS players (
    id   UUID        NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS rounds (
    id         UUID         NOT NULL PRIMARY KEY,
    created_at DATETIME     NOT NULL,
    creator_id UUID         NULL,
    difficulty ENUM('EASY', 'MIDDLE', 'HARD') NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_rounds_creator
        FOREIGN KEY (creator_id) REFERENCES players (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS tabu_words (
    id              UUID         NOT NULL PRIMARY KEY,
    word            VARCHAR(255) NOT NULL,
    forbidden_words JSON         NOT NULL,
    round_index     INT          NOT NULL,
    round_id        UUID         NOT NULL,
    CONSTRAINT fk_tabu_words_round
        FOREIGN KEY (round_id) REFERENCES rounds (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS solution_attempts (
    id            UUID     NOT NULL PRIMARY KEY,
    solved        BOOLEAN  NOT NULL,
    submitted_at  DATETIME NOT NULL,
    prompt        TEXT     NOT NULL,
    ai_response   TEXT     NULL,
    player_id     UUID     NOT NULL,
    tabu_word_id  UUID     NOT NULL,
    CONSTRAINT fk_solution_attempts_player
        FOREIGN KEY (player_id) REFERENCES players (id) ON DELETE CASCADE,
    CONSTRAINT fk_solution_attempts_tabu_word
        FOREIGN KEY (tabu_word_id) REFERENCES tabu_words (id) ON DELETE CASCADE
);
