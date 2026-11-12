package org.example.tabu.rest.dto;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Every validation rule and {@code toDomain} conversion of the request records, in one place. */
class RequestDtoValidationTest {

    private static final UUID ID = UUID.randomUUID();
    private static final List<String> FORBIDDEN = List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk");

    private static void assertRejected(Runnable validation) {
        assertThrows(BusinessRuleViolationException.class, validation::run);
    }

    // --- players ---------------------------------------------------------------------------

    @Test
    void playerCreateNeedsNonBlankNameButNoId() {
        assertDoesNotThrow(new PlayerRequestDTO(null, "Alice")::validateForCreate);
        assertRejected(new PlayerRequestDTO(null, " ")::validateForCreate);
        assertRejected(new PlayerRequestDTO(null, null)::validateForCreate);
    }

    @Test
    void playerUpdateNeedsIdAndName() {
        assertDoesNotThrow(new PlayerRequestDTO(ID, "Alice")::validateForUpdate);
        assertRejected(new PlayerRequestDTO(null, "Alice")::validateForUpdate);
        assertRejected(new PlayerRequestDTO(ID, "")::validateForUpdate);
    }

    @Test
    void playerToDomainKeepsGivenIdOrGeneratesOne() {
        assertEquals(new Player(ID, "Alice"), new PlayerRequestDTO(ID, "Alice").toDomain());
        assertNotNull(new PlayerRequestDTO(null, "Alice").toDomain().id());
    }

    // --- rounds ----------------------------------------------------------------------------

    @Test
    void roundCreateNeedsCreatorAndDifficulty() {
        assertDoesNotThrow(new RoundCreateRequestDTO(ID, Round.Difficulty.EASY)::validate);
        assertRejected(new RoundCreateRequestDTO(null, Round.Difficulty.EASY)::validate);
        assertRejected(new RoundCreateRequestDTO(ID, null)::validate);
    }

    @Test
    void roundUpdateNeedsIdCreatedAtAndDifficultyButCreatorIsOptional() {
        LocalDateTime now = LocalDateTime.now();
        assertDoesNotThrow(new RoundUpdateRequestDTO(ID, now, null, Round.Difficulty.HARD, true)::validate);
        assertRejected(new RoundUpdateRequestDTO(null, now, null, Round.Difficulty.HARD, true)::validate);
        assertRejected(new RoundUpdateRequestDTO(ID, null, null, Round.Difficulty.HARD, true)::validate);
        assertRejected(new RoundUpdateRequestDTO(ID, now, null, null, true)::validate);
    }

    @Test
    void roundUpdateToDomainUsesTheResolvedCreator() {
        LocalDateTime now = LocalDateTime.now();
        Player creator = new Player(UUID.randomUUID(), "Alice");

        Round round = new RoundUpdateRequestDTO(ID, now, creator.id(), Round.Difficulty.MIDDLE, true).toDomain(creator);

        assertEquals(new Round(ID, now, creator, Round.Difficulty.MIDDLE, true), round);
    }

    // --- tabu words ------------------------------------------------------------------------

    private static TabuWordRequestDTO word(UUID id, String word, List<String> forbidden, int index, UUID roundId) {
        return new TabuWordRequestDTO(id, word, forbidden, index, roundId);
    }

    @Test
    void tabuWordCreateAcceptsAnySizedNonEmptyForbiddenList() {
        assertDoesNotThrow(word(null, "Elephant", FORBIDDEN, 0, ID)::validateForCreate);
        assertDoesNotThrow(word(null, "Elephant", List.of("only-one"), 0, ID)::validateForCreate);
    }

    @Test
    void tabuWordRejectsBlankWord() {
        assertRejected(word(null, " ", FORBIDDEN, 0, ID)::validateForCreate);
    }

    @Test
    void tabuWordRejectsMissingEmptyOrBlankForbiddenWords() {
        assertRejected(word(null, "Elephant", null, 0, ID)::validateForCreate);
        assertRejected(word(null, "Elephant", List.of(), 0, ID)::validateForCreate);
        assertRejected(word(null, "Elephant", List.of("Trunk", " "), 0, ID)::validateForCreate);
        assertRejected(word(null, "Elephant", Arrays.asList("Trunk", null), 0, ID)::validateForCreate);
    }

    @Test
    void tabuWordRejectsNegativeIndexAndMissingRound() {
        assertRejected(word(null, "Elephant", FORBIDDEN, -1, ID)::validateForCreate);
        assertRejected(word(null, "Elephant", FORBIDDEN, 0, null)::validateForCreate);
    }

    @Test
    void tabuWordUpdateAdditionallyNeedsId() {
        assertDoesNotThrow(word(ID, "Elephant", FORBIDDEN, 0, ID)::validateForUpdate);
        assertRejected(word(null, "Elephant", FORBIDDEN, 0, ID)::validateForUpdate);
    }

    @Test
    void tabuWordToDomainKeepsGivenIdOrGeneratesOne() {
        Round round = new Round(ID, LocalDateTime.now(), null, Round.Difficulty.EASY, false);

        assertEquals(new TabuWord(ID, "Elephant", FORBIDDEN, 2, round),
                word(ID, "Elephant", FORBIDDEN, 2, ID).toDomain(round));
        assertNotNull(word(null, "Elephant", FORBIDDEN, 2, ID).toDomain(round).id());
    }

    // --- solution attempts -----------------------------------------------------------------

    @Test
    void solutionAttemptNeedsPlayerWordAndPrompt() {
        assertDoesNotThrow(new SolutionAttemptRequestDTO(ID, ID, "a clue")::validate);
        assertRejected(new SolutionAttemptRequestDTO(null, ID, "a clue")::validate);
        assertRejected(new SolutionAttemptRequestDTO(ID, null, "a clue")::validate);
        assertRejected(new SolutionAttemptRequestDTO(ID, ID, " ")::validate);
    }
}
