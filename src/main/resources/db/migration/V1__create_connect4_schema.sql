-- =====================================================================
-- Connect4 backend initial schema
--
-- The Connect4 board is 7 columns x 6 rows and is persisted as a fixed
-- width string of 42 characters, row-major order (top row first, left to
-- right). Each character represents one cell:
--     'E' = empty, 'R' = red (player 1), 'Y' = yellow (player 2)
-- =====================================================================

CREATE TABLE game (
    id           BIGSERIAL    PRIMARY KEY,
    game_type    VARCHAR(16)  NOT NULL CHECK (game_type IN ('HUMAN_VS_HUMAN', 'HUMAN_VS_AI')),
    status       VARCHAR(16)  NOT NULL DEFAULT 'IN_PROGRESS'
                 CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'ARCHIVED')),
    player1_name VARCHAR(255) NOT NULL,
    player2_name VARCHAR(255) NOT NULL,
    board        VARCHAR(42)  NOT NULL DEFAULT 'EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE'
                 CHECK (length(board) = 42),
    current_turn SMALLINT     NOT NULL DEFAULT 1 CHECK (current_turn IN (1, 2)),
    winner       SMALLINT     CHECK (winner IN (0, 1, 2)),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

COMMENT ON COLUMN game.board        IS '7x6 board, 42 chars row-major: E=empty, R=player1, Y=player2';
COMMENT ON COLUMN game.current_turn IS 'Player whose move is next: 1 = player 1, 2 = player 2';
COMMENT ON COLUMN game.winner       IS 'NULL = in progress, 0 = draw, 1 = player 1, 2 = player 2';
COMMENT ON COLUMN game.status       IS 'IN_PROGRESS, COMPLETED or ARCHIVED (ARCHIVED is hidden from the game list)';

CREATE INDEX idx_game_status ON game (status);
CREATE INDEX idx_game_updated_at ON game (updated_at DESC);

-- Move history for each game (replay / validation).
CREATE TABLE game_move (
    id           BIGSERIAL   PRIMARY KEY,
    game_id      BIGINT      NOT NULL REFERENCES game (id) ON DELETE CASCADE,
    player       SMALLINT    NOT NULL CHECK (player IN (1, 2)),
    board_column SMALLINT    NOT NULL CHECK (board_column BETWEEN 1 AND 7),
    move_number  SMALLINT    NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_game_move UNIQUE (game_id, move_number)
);

CREATE INDEX idx_game_move_game_id ON game_move (game_id);
