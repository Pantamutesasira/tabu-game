package org.example.tabu.dao;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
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

class TabuWordDaoImplTest extends AbstractDaoIntegrationTest {

    private final Dao<Player> playerDao = new PlayerDaoImpl();
    private final Dao<Round> roundDao = new RoundDaoImpl();
    private final TabuWordDao tabuWordDao = new TabuWordDaoImpl();

    private Round createRound() {
        Player creator = playerDao.create(new Player(null, "Alice"));
        return roundDao.create(new Round(null, LocalDateTime.now(), creator, Round.Difficulty.MIDDLE, false));
    }

    @Test
    void createAndFindByIdRoundTripsForbiddenWords() {
        Round round = createRound();
        TabuWord word = new TabuWord(null, "Elephant", List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), 0, round);

        TabuWord created = tabuWordDao.create(word);

        Optional<TabuWord> found = tabuWordDao.findById(created.id());
        assertTrue(found.isPresent());
        assertEquals("Elephant", found.get().word());
        assertEquals(List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), found.get().forbiddenWords());
        assertEquals(round.id(), found.get().round().id());
    }

    @Test
    void forbiddenWordsWithQuotesNewlinesCommasAndUnicodeSurviveTheJsonColumn() {
        Round round = createRound();
        List<String> awkward = List.of("say \"hi\"", "line1\nline2", "tab\there", "a,b", "back\\slash", "Käse");

        TabuWord created = tabuWordDao.create(new TabuWord(null, "Word", awkward, 0, round));

        assertEquals(awkward, tabuWordDao.findById(created.id()).orElseThrow().forbiddenWords());
    }

    @Test
    void findAllReturnsAllWords() {
        Round round = createRound();
        tabuWordDao.create(new TabuWord(null, "A", List.of("1", "2", "3", "4", "5"), 0, round));
        tabuWordDao.create(new TabuWord(null, "B", List.of("1", "2", "3", "4", "5"), 1, round));

        List<TabuWord> words = tabuWordDao.findAll();

        assertEquals(2, words.size());
    }

    @Test
    void findByRoundIdOrdersByRoundIndex() {
        Round round = createRound();
        tabuWordDao.create(new TabuWord(null, "Second", List.of("1", "2", "3", "4", "5"), 1, round));
        tabuWordDao.create(new TabuWord(null, "First", List.of("1", "2", "3", "4", "5"), 0, round));

        List<TabuWord> words = ((TabuWordDaoImpl) tabuWordDao).findByRoundId(round.id());

        assertEquals("First", words.get(0).word());
        assertEquals("Second", words.get(1).word());
    }

    @Test
    void updateChangesWordAndForbiddenWords() {
        Round round = createRound();
        TabuWord created = tabuWordDao.create(new TabuWord(null, "A", List.of("1", "2", "3", "4", "5"), 0, round));

        TabuWord updated = tabuWordDao.update(new TabuWord(created.id(), "B", List.of("6", "7", "8", "9", "10"), 0, round));

        assertEquals("B", updated.word());
        assertEquals(List.of("6", "7", "8", "9", "10"), tabuWordDao.findById(created.id()).orElseThrow().forbiddenWords());
    }

    @Test
    void updateThrowsWhenTabuWordMissing() {
        Round round = createRound();
        assertThrows(EntityNotFoundException.class,
                () -> tabuWordDao.update(new TabuWord(UUID.randomUUID(), "Ghost", List.of("1", "2", "3", "4", "5"), 0, round)));
    }

    @Test
    void deleteThrowsWhenTabuWordMissing() {
        assertThrows(EntityNotFoundException.class, () -> tabuWordDao.delete(UUID.randomUUID()));
    }

    @Test
    void createThrowsBusinessRuleViolationWhenRoundDoesNotExist() {
        Round ghostRound = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.MIDDLE, false);
        TabuWord word = new TabuWord(null, "Ghost", List.of("1", "2", "3", "4", "5"), 0, ghostRound);

        assertThrows(BusinessRuleViolationException.class, () -> tabuWordDao.create(word));
    }

    @Test
    void fromJsonHandlesEmptyListAndEscapes() {
        assertEquals(List.of(), AbstractJdbcDao.fromJson("[]"));
        assertEquals(List.of("a\\b", "c\"d"), AbstractJdbcDao.fromJson("[\"a\\\\b\",\"c\\\"d\"]"));
    }

    @Test
    void fromJsonRejectsStoredValuesThatAreNotAListOfStrings() {
        assertThrows(DaoException.class, () -> AbstractJdbcDao.fromJson("{\"not\": \"a list\"}"));
    }

    @Test
    void findByRoundIdIsAccessibleViaTheDaoInterfaceType() {
        Round round = createRound();
        tabuWordDao.create(new TabuWord(null, "First", List.of("1", "2", "3", "4", "5"), 0, round));
        tabuWordDao.create(new TabuWord(null, "Second", List.of("1", "2", "3", "4", "5"), 1, round));

        TabuWordDao daoAsInterface = tabuWordDao;
        List<TabuWord> words = daoAsInterface.findByRoundId(round.id());

        assertEquals(2, words.size());
    }

    @Test
    void createAndFindByIdRoundTripsForbiddenWordsWithCreatorlessRound() {
        Round round = roundDao.create(new Round(null, LocalDateTime.now(), null, Round.Difficulty.MIDDLE, false));
        TabuWord word = new TabuWord(null, "Elephant", List.of("1", "2", "3", "4", "5"), 0, round);

        TabuWord created = tabuWordDao.create(word);

        Optional<TabuWord> found = tabuWordDao.findById(created.id());
        assertTrue(found.isPresent());
        assertNull(found.get().round().creator());
    }
}
