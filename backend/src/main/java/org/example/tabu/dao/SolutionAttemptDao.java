package org.example.tabu.dao;

import org.example.tabu.model.SolutionAttempt;

import java.util.List;
import java.util.UUID;

public interface SolutionAttemptDao extends Dao<SolutionAttempt> {

    /** Business rule (Sprint 1a): a player may submit at most this many attempts per tabu word. */
    int MAX_ATTEMPTS_PER_TABU_WORD = 4;

    /** Player-facing message shared by every place that enforces {@link #MAX_ATTEMPTS_PER_TABU_WORD}. */
    String ATTEMPTS_USED_UP_MESSAGE =
            "Du hast alle " + MAX_ATTEMPTS_PER_TABU_WORD + " Versuche für diese Karte verbraucht.";

    /** Returns attempts matching every non-null filter; both {@code null} returns all attempts. */
    List<SolutionAttempt> findByFilter(UUID playerId, UUID roundId);

    /** Number of attempts a player has already submitted for a given tabu word. */
    int countAttempts(UUID playerId, UUID tabuWordId);
}
