package com.github.davejones74.connect4.repository;

import com.github.davejones74.connect4.entity.GameMove;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameMoveRepository extends JpaRepository<GameMove, Long> {

    int countByGameId(Long gameId);
}
