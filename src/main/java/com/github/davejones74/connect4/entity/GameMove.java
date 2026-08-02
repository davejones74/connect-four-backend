package com.github.davejones74.connect4.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "game_move")
public class GameMove {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "player", nullable = false)
    private Short player;

    @Column(name = "board_column", nullable = false)
    private Short column;

    @Column(name = "move_number", nullable = false)
    private Short moveNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Short getPlayer() {
        return player;
    }

    public void setPlayer(Short player) {
        this.player = player;
    }

    public Short getColumn() {
        return column;
    }

    public void setColumn(Short column) {
        this.column = column;
    }

    public Short getMoveNumber() {
        return moveNumber;
    }

    public void setMoveNumber(Short moveNumber) {
        this.moveNumber = moveNumber;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
