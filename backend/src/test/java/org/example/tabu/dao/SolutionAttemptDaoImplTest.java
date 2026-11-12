package org.example.tabu.dao;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolutionAttemptDaoImplTest extends AbstractDaoIntegrationTest {

    private final Dao<Player> playerDao = new PlayerDaoImpl();
    private final Dao<Round> roundDao = new RoundDaoImpl();
    private final TabuWordDao tabuWordDao = new TabuWordDaoImpl();
    private final SolutionAttemptDao solutionAttemptDao = new SolutionAttemptDaoImpl();

    private TabuWord createTabuWord() {
        Player creator = playerDao.create(new Player(null, "Creator"));
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), creator, Round.Difficulty.HARD, true));
        return tabuWordDao.create(new TabuWord(null, "Elephant", List.of("1", "2", "3", "4", "5"), 0, round));
    }

    private Player createPlayer() {
        return playerDao.create(new Player(null, "Player"));
    }

    @Test
    void createAndFindByIdRoundTrips() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();
        SolutionAttempt attempt = new SolutionAttempt(null, false, LocalDateTime.now(), "describe it", "It's an animal", player, tabuWord);

        SolutionAttempt created = solutionAttemptDao.create(attempt);

        Optional<SolutionAttempt> found = solutionAttemptDao.findById(created.id());
        assertTrue(found.isPresent());
        assertEquals("describe it", found.get().prompt());
        assertEquals(player.id(), found.get().player().id());
        assertEquals(tabuWord.id(), found.get().tabuWord().id());
    }

    @Test
    void findAllReturnsAllAttempts() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", player, tabuWord));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", player, tabuWord));

        List<SolutionAttempt> attempts = solutionAttemptDao.findAll();

        assertEquals(2, attempts.size());
    }

    @Test
    void fifthAttemptForSameTabuWordIsRejected() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();
        for (int i = 0; i < 4; i++) {
            solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p" + i, "r" + i, player, tabuWord));
        }

        assertThrows(BusinessRuleViolationException.class,
                () -> solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p5", "r5", player, tabuWord)));
    }

    @Test
    void createThrowsWhenPlayerDoesNotExist() {
        TabuWord tabuWord = createTabuWord();
        Player ghostPlayer = new Player(UUID.randomUUID(), "Ghost");

        assertThrows(BusinessRuleViolationException.class,
                () -> solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", ghostPlayer, tabuWord)));
    }

    @Test
    void updateChangesSolvedFlag() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();
        SolutionAttempt created = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));

        SolutionAttempt updated = solutionAttemptDao.update(
                new SolutionAttempt(created.id(), true, created.submittedAt(), created.prompt(), "solved!", player, tabuWord));

        assertTrue(updated.solved());
        assertTrue(solutionAttemptDao.findById(created.id()).orElseThrow().solved());
    }

    @Test
    void updateThrowsWhenAttemptMissing() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();
        assertThrows(EntityNotFoundException.class, () -> solutionAttemptDao.update(
                new SolutionAttempt(UUID.randomUUID(), true, LocalDateTime.now(), "p", "r", player, tabuWord)));
    }

    @Test
    void deleteThrowsWhenAttemptMissing() {
        assertThrows(EntityNotFoundException.class, () -> solutionAttemptDao.delete(UUID.randomUUID()));
    }

    @Test
    void countAttemptsIsZeroInitiallyAndIncrementsAfterCreate() {
        Player player = createPlayer();
        TabuWord tabuWord = createTabuWord();

        assertEquals(0, solutionAttemptDao.countAttempts(player.id(), tabuWord.id()));

        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", player, tabuWord));
        assertEquals(1, solutionAttemptDao.countAttempts(player.id(), tabuWord.id()));

        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", player, tabuWord));
        assertEquals(2, solutionAttemptDao.countAttempts(player.id(), tabuWord.id()));
    }

    @Test
    void findByFilterReturnsAllAttemptsWhenNoFilterGiven() {
        Player playerA = createPlayer();
        Player playerB = createPlayer();
        TabuWord tabuWordA = createTabuWord();
        TabuWord tabuWordB = createTabuWord();
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", playerA, tabuWordA));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", playerB, tabuWordB));

        List<SolutionAttempt> all = solutionAttemptDao.findByFilter(null, null);

        assertEquals(2, all.size());
    }

    @Test
    void findByFilterByPlayerIdOnlyReturnsThatPlayersAttempts() {
        Player playerA = createPlayer();
        Player playerB = createPlayer();
        TabuWord tabuWordA = createTabuWord();
        TabuWord tabuWordB = createTabuWord();
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", playerA, tabuWordA));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", playerB, tabuWordB));

        List<SolutionAttempt> byPlayerA = solutionAttemptDao.findByFilter(playerA.id(), null);

        assertEquals(1, byPlayerA.size());
        assertEquals(playerA.id(), byPlayerA.get(0).player().id());
    }

    @Test
    void findByFilterByRoundIdOnlyReturnsThatRoundsAttempts() {
        Player playerA = createPlayer();
        Player playerB = createPlayer();
        TabuWord tabuWordA = createTabuWord();
        TabuWord tabuWordB = createTabuWord();
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", playerA, tabuWordA));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", playerB, tabuWordB));

        List<SolutionAttempt> byRoundA = solutionAttemptDao.findByFilter(null, tabuWordA.round().id());

        assertEquals(1, byRoundA.size());
        assertEquals(tabuWordA.round().id(), byRoundA.get(0).tabuWord().round().id());
    }

    @Test
    void findByFilterByPlayerIdAndRoundIdCombinesBothFilters() {
        Player playerA = createPlayer();
        Player playerB = createPlayer();
        TabuWord tabuWordA = createTabuWord();
        TabuWord tabuWordB = createTabuWord();
        // playerA attempts on both rounds' tabu words, playerB only on tabuWordB's round.
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p1", "r1", playerA, tabuWordA));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p2", "r2", playerA, tabuWordB));
        solutionAttemptDao.create(new SolutionAttempt(null, false, LocalDateTime.now(), "p3", "r3", playerB, tabuWordB));

        List<SolutionAttempt> combined = solutionAttemptDao.findByFilter(playerA.id(), tabuWordB.round().id());

        assertEquals(1, combined.size());
        assertEquals(playerA.id(), combined.get(0).player().id());
        assertEquals(tabuWordB.round().id(), combined.get(0).tabuWord().round().id());
    }

    @Test
    void findByIdWithCreatorlessRoundReturnsNullCreator() {
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), null, Round.Difficulty.HARD, true));
        TabuWord tabuWord = tabuWordDao.create(new TabuWord(null, "Elephant", List.of("1", "2", "3", "4", "5"), 0, round));
        Player player = createPlayer();
        SolutionAttempt created = solutionAttemptDao.create(
                new SolutionAttempt(null, false, LocalDateTime.now(), "p", "r", player, tabuWord));

        Optional<SolutionAttempt> found = solutionAttemptDao.findById(created.id());

        assertTrue(found.isPresent());
        assertNull(found.get().tabuWord().round().creator());
    }
}
