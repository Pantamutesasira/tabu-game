package org.example.tabu.dao;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CascadingDeleteTest extends AbstractDaoIntegrationTest {

    private final Dao<Player> playerDao = new PlayerDaoImpl();
    private final Dao<Round> roundDao = new RoundDaoImpl();
    private final TabuWordDao tabuWordDao = new TabuWordDaoImpl();
    private final SolutionAttemptDao solutionAttemptDao = new SolutionAttemptDaoImpl();

    /** A player who created a round with one card and made one attempt on it. */
    private record Scenario(Player player, Round round, TabuWord tabuWord, SolutionAttempt attempt) {
    }

    private Scenario seed() {
        Player player = playerDao.create(new Player(null, "Alice"));
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), player, Round.Difficulty.EASY, false));
        TabuWord tabuWord = tabuWordDao.create(new TabuWord(null, "Word", List.of("1", "2", "3", "4", "5"), 0, round));
        SolutionAttempt attempt = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));
        return new Scenario(player, round, tabuWord, attempt);
    }

    @Test
    void deletingPlayerKeepsRoundsButDeletesTheirAttempts() {
        Scenario s = seed();

        playerDao.delete(s.player().id());

        assertNull(roundDao.findById(s.round().id()).orElseThrow().creator());
        assertTrue(solutionAttemptDao.findById(s.attempt().id()).isEmpty());
    }

    @Test
    void deletingRoundDeletesItsWordsAndTheirAttempts() {
        Scenario s = seed();

        roundDao.delete(s.round().id());

        assertTrue(tabuWordDao.findById(s.tabuWord().id()).isEmpty());
        assertTrue(solutionAttemptDao.findById(s.attempt().id()).isEmpty());
    }

    @Test
    void deletingTabuWordDeletesItsAttempts() {
        Scenario s = seed();

        tabuWordDao.delete(s.tabuWord().id());

        assertTrue(solutionAttemptDao.findById(s.attempt().id()).isEmpty());
    }
}
