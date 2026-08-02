-- =====================================================================
-- Connect4 backend: add player type and AI level support to game
--
-- Player 1 and Player 2 can each be a Human or an AI. When a player is
-- an AI the difficulty level is one of A1 (easiest) through A10
-- (hardest). The level is NULL for a human player.
-- =====================================================================

ALTER TABLE game
    ADD COLUMN player1_type     VARCHAR(5) NOT NULL DEFAULT 'HUMAN'
        CHECK (player1_type IN ('HUMAN', 'AI')),
    ADD COLUMN player1_ai_level VARCHAR(3)
        CHECK (player1_ai_level IN ('A1', 'A2', 'A3', 'A4', 'A5', 'A6', 'A7', 'A8', 'A9', 'A10')),
    ADD COLUMN player2_type     VARCHAR(5) NOT NULL DEFAULT 'HUMAN'
        CHECK (player2_type IN ('HUMAN', 'AI')),
    ADD COLUMN player2_ai_level VARCHAR(3)
        CHECK (player2_ai_level IN ('A1', 'A2', 'A3', 'A4', 'A5', 'A6', 'A7', 'A8', 'A9', 'A10'));

ALTER TABLE game
    ADD CONSTRAINT chk_game_player1_ai_level CHECK (
        (player1_type = 'AI' AND player1_ai_level IS NOT NULL)
        OR (player1_type = 'HUMAN' AND player1_ai_level IS NULL)
    ),
    ADD CONSTRAINT chk_game_player2_ai_level CHECK (
        (player2_type = 'AI' AND player2_ai_level IS NOT NULL)
        OR (player2_type = 'HUMAN' AND player2_ai_level IS NULL)
    );

COMMENT ON COLUMN game.player1_type     IS 'Type of player 1: HUMAN or AI';
COMMENT ON COLUMN game.player1_ai_level IS 'AI difficulty for player 1 (A1-A10); NULL when player 1 is human';
COMMENT ON COLUMN game.player2_type     IS 'Type of player 2: HUMAN or AI';
COMMENT ON COLUMN game.player2_ai_level IS 'AI difficulty for player 2 (A1-A10); NULL when player 2 is human';
