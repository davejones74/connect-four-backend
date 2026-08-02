package com.github.davejones74.connect4.repository;

import com.github.davejones74.connect4.entity.GameBoard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameBoardRepository extends JpaRepository<GameBoard, Long> {

    Optional<GameBoard> findByGameId(Long gameId);

    boolean existsByGameId(Long gameId);
}
