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

    private final PlayerDao playerDao = new PlayerDaoImpl();
    private final RoundDao roundDao = new RoundDaoImpl();
    private final TabuWordDao tabuWordDao = new TabuWordDaoImpl();
    private final SolutionAttemptDao solutionAttemptDao = new SolutionAttemptDaoImpl();

    @Test
    void deletingPlayerKeepsRoundsButDeletesTheirAttempts() {
        Player player = playerDao.create(new Player(null, "Alice"));
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), player, Round.Difficulty.EASY, false));
        TabuWord tabuWord = tabuWordDao.create(new TabuWord(null, "Word", List.of("1", "2", "3", "4", "5"), 0, round));
        SolutionAttempt attempt = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));

        playerDao.delete(player.id());

        Round survivingRound = roundDao.findById(round.id()).orElseThrow();
        assertNull(survivingRound.creator());
        assertTrue(solutionAttemptDao.findById(attempt.id()).isEmpty());
    }

    @Test
    void deletingRoundDeletesItsWordsAndTheirAttempts() {
        Player player = playerDao.create(new Player(null, "Alice"));
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), player, Round.Difficulty.EASY, false));
        TabuWord tabuWord = tabuWordDao.create(new TabuWord(null, "Word", List.of("1", "2", "3", "4", "5"), 0, round));
        SolutionAttempt attempt = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));

        roundDao.delete(round.id());

        assertTrue(tabuWordDao.findById(tabuWord.id()).isEmpty());
        assertTrue(solutionAttemptDao.findById(attempt.id()).isEmpty());
    }

    @Test
    void deletingTabuWordDeletesItsAttempts() {
        Player player = playerDao.create(new Player(null, "Alice"));
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), player, Round.Difficulty.EASY, false));
        TabuWord tabuWord = tabuWordDao.create(new TabuWord(null, "Word", List.of("1", "2", "3", "4", "5"), 0, round));
        SolutionAttempt attempt = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));

        tabuWordDao.delete(tabuWord.id());

        assertTrue(solutionAttemptDao.findById(attempt.id()).isEmpty());
    }
}
