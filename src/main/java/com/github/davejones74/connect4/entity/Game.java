package com.github.davejones74.connect4.entity;

import com.github.davejones74.connect4.entity.enums.AiLevel;
import com.github.davejones74.connect4.entity.enums.GameStatus;
import com.github.davejones74.connect4.entity.enums.GameType;
import com.github.davejones74.connect4.entity.enums.PlayerType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "game")
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "game_type", nullable = false, length = 16)
    private GameType gameType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private GameStatus status = GameStatus.IN_PROGRESS;

    @Column(name = "player1_name", nullable = false, length = 255)
    private String player1Name;

    @Column(name = "player2_name", nullable = false, length = 255)
    private String player2Name;

    @Enumerated(EnumType.STRING)
    @Column(name = "player1_type", nullable = false, length = 5)
    private PlayerType player1Type = PlayerType.HUMAN;

    @Enumerated(EnumType.STRING)
    @Column(name = "player1_ai_level", length = 3)
    private AiLevel player1AiLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "player2_type", nullable = false, length = 5)
    private PlayerType player2Type = PlayerType.HUMAN;

    @Enumerated(EnumType.STRING)
    @Column(name = "player2_ai_level", length = 3)
    private AiLevel player2AiLevel;

    @Column(name = "current_turn", nullable = false)
    private Short currentTurn = 1;

    @Column(name = "winner")
    private Short winner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToOne(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private GameBoard board;

    @PrePersist
    public void prePersist() {
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public GameType getGameType() {
        return gameType;
    }

    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public String getPlayer1Name() {
        return player1Name;
    }

    public void setPlayer1Name(String player1Name) {
        this.player1Name = player1Name;
    }

    public String getPlayer2Name() {
        return player2Name;
    }

    public void setPlayer2Name(String player2Name) {
        this.player2Name = player2Name;
    }

    public PlayerType getPlayer1Type() {
        return player1Type;
    }

    public void setPlayer1Type(PlayerType player1Type) {
        this.player1Type = player1Type;
    }

    public AiLevel getPlayer1AiLevel() {
        return player1AiLevel;
    }

    public void setPlayer1AiLevel(AiLevel player1AiLevel) {
        this.player1AiLevel = player1AiLevel;
    }

    public PlayerType getPlayer2Type() {
        return player2Type;
    }

    public void setPlayer2Type(PlayerType player2Type) {
        this.player2Type = player2Type;
    }

    public AiLevel getPlayer2AiLevel() {
        return player2AiLevel;
    }

    public void setPlayer2AiLevel(AiLevel player2AiLevel) {
        this.player2AiLevel = player2AiLevel;
    }

    public Short getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(Short currentTurn) {
        this.currentTurn = currentTurn;
    }

    public Short getWinner() {
        return winner;
    }

    public void setWinner(Short winner) {
        this.winner = winner;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public GameBoard getBoard() {
        return board;
    }

    public void setBoard(GameBoard board) {
        this.board = board;
    }
}
