package org.example.tabu.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * @param creator nullable: a round survives deletion of the player who created it
 *                ({@link org.example.tabu.dao.PlayerDao#delete(UUID)}).
 */
public record Round(UUID id, LocalDateTime createdAt, Player creator, Difficulty difficulty, boolean active) {

    public enum Difficulty {
        EASY, MIDDLE, HARD
    }
}
