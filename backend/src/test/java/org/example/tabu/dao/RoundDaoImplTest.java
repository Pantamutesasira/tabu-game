package org.example.tabu.dao;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoundDaoImplTest extends AbstractDaoIntegrationTest {

    private final Dao<Player> playerDao = new PlayerDaoImpl();
    private final Dao<Round> roundDao = new RoundDaoImpl();

    private Round newRound(Player creator) {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        return new Round(null, now, creator, Round.Difficulty.EASY, false);
    }

    @Test
    void createAndFindByIdIncludesCreator() {
        Player creator = playerDao.create(new Player(null, "Alice"));

        Round created = roundDao.create(newRound(creator));

        Optional<Round> found = roundDao.findById(created.id());
        assertTrue(found.isPresent());
        assertEquals(creator.id(), found.get().creator().id());
        assertEquals(Round.Difficulty.EASY, found.get().difficulty());
        assertFalse(found.get().active());
    }

    @Test
    void createWithoutCreatorAllowed() {
        Round created = roundDao.create(newRound(null));

        Round found = roundDao.findById(created.id()).orElseThrow();
        assertNull(found.creator());
    }

    @Test
    void findAllReturnsAllRounds() {
        Player creator = playerDao.create(new Player(null, "Alice"));
        roundDao.create(newRound(creator));
        roundDao.create(newRound(creator));

        List<Round> rounds = roundDao.findAll();

        assertEquals(2, rounds.size());
    }

    @Test
    void updateChangesActiveFlag() {
        Player creator = playerDao.create(new Player(null, "Alice"));
        Round created = roundDao.create(newRound(creator));

        Round updated = roundDao.update(new Round(created.id(), created.createdAt(), creator, created.difficulty(), true));

        assertTrue(updated.active());
        assertTrue(roundDao.findById(created.id()).orElseThrow().active());
    }

    @Test
    void updateThrowsWhenRoundMissing() {
        Player creator = playerDao.create(new Player(null, "Alice"));
        assertThrows(EntityNotFoundException.class,
                () -> roundDao.update(new Round(UUID.randomUUID(), LocalDateTime.now(), creator, Round.Difficulty.EASY, false)));
    }

    @Test
    void deleteThrowsWhenRoundMissing() {
        assertThrows(EntityNotFoundException.class, () -> roundDao.delete(UUID.randomUUID()));
    }

    @Test
    void createThrowsBusinessRuleViolationWhenCreatorDoesNotExist() {
        Player ghostCreator = new Player(UUID.randomUUID(), "Ghost");

        assertThrows(BusinessRuleViolationException.class, () -> roundDao.create(newRound(ghostCreator)));
    }

    @Test
    void createWithExplicitIdUsesProvidedId() {
        UUID explicitId = UUID.randomUUID();
        Round round = new Round(explicitId, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), null, Round.Difficulty.EASY, false);

        Round created = roundDao.create(round);

        assertEquals(explicitId, created.id());
    }
}
