package org.example.tabu.dao;

import org.example.tabu.model.SolutionAttempt;

import java.util.List;
import java.util.UUID;

public interface SolutionAttemptDao extends Dao<SolutionAttempt> {

    /** Returns attempts matching every non-null filter; both {@code null} returns all attempts. */
    List<SolutionAttempt> findByFilter(UUID playerId, UUID roundId);

    /** Number of attempts a player has already submitted for a given tabu word. */
    int countAttempts(UUID playerId, UUID tabuWordId);
}
