-- =====================================================================
-- Connect4 backend: introduce the game_board table
--
-- The board is normalised out of the game table into its own game_board
-- table, one per game. Existing board data is migrated before the old
-- game.board column is dropped.
-- =====================================================================

CREATE TABLE game_board (
    id         BIGSERIAL    PRIMARY KEY,
    game_id    BIGINT       NOT NULL UNIQUE REFERENCES game (id) ON DELETE CASCADE,
    board      VARCHAR(42)  NOT NULL DEFAULT 'EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE'
               CHECK (length(board) = 42),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

COMMENT ON COLUMN game_board.board IS '7x6 board, 42 chars row-major: E=empty, R=player1, Y=player2';

CREATE INDEX idx_game_board_game_id ON game_board (game_id);

INSERT INTO game_board (game_id, board)
SELECT id, board
FROM game;

ALTER TABLE game DROP COLUMN board;
