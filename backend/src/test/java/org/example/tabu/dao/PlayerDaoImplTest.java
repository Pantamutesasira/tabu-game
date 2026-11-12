package org.example.tabu.dao;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerDaoImplTest extends AbstractDaoIntegrationTest {

    private final Dao<Player> playerDao = new PlayerDaoImpl();

    @Test
    void createAndFindById() {
        Player created = playerDao.create(new Player(null, "Alice"));

        Optional<Player> found = playerDao.findById(created.id());

        assertTrue(found.isPresent());
        assertEquals("Alice", found.get().name());
    }

    @Test
    void createWithAnAlreadyUsedIdIsReportedAsBusinessRuleViolation() {
        Player created = playerDao.create(new Player(null, "Alice"));

        assertThrows(BusinessRuleViolationException.class,
                () -> playerDao.create(new Player(created.id(), "Mallory")));
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(playerDao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllReturnsAllPlayers() {
        playerDao.create(new Player(null, "Alice"));
        playerDao.create(new Player(null, "Bob"));

        List<Player> players = playerDao.findAll();

        assertEquals(2, players.size());
    }

    @Test
    void updateChangesName() {
        Player created = playerDao.create(new Player(null, "Alice"));

        Player updated = playerDao.update(new Player(created.id(), "Alice Updated"));

        assertEquals("Alice Updated", updated.name());
        assertEquals("Alice Updated", playerDao.findById(created.id()).orElseThrow().name());
    }

    @Test
    void updateThrowsWhenPlayerMissing() {
        assertThrows(EntityNotFoundException.class,
                () -> playerDao.update(new Player(UUID.randomUUID(), "Ghost")));
    }

    @Test
    void deleteRemovesPlayer() {
        Player created = playerDao.create(new Player(null, "Alice"));

        playerDao.delete(created.id());

        assertTrue(playerDao.findById(created.id()).isEmpty());
    }

    @Test
    void deleteThrowsWhenPlayerMissing() {
        assertThrows(EntityNotFoundException.class, () -> playerDao.delete(UUID.randomUUID()));
    }
}
