package org.example.tabu.rest.dto;

import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolutionAttemptRequestDTOTest {

    private SolutionAttemptRequestDTO validDto() {
        SolutionAttemptRequestDTO dto = new SolutionAttemptRequestDTO();
        dto.setPlayerId(UUID.randomUUID().toString());
        dto.setTabuWordId(UUID.randomUUID().toString());
        dto.setPrompt("Describe a big grey animal");
        return dto;
    }

    @Test
    void validatePassesWithFullyPopulatedDto() {
        assertDoesNotThrow(validDto()::validate);
    }

    @Test
    void validateThrowsWhenPlayerIdMissing() {
        SolutionAttemptRequestDTO dto = validDto();
        dto.setPlayerId(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenPlayerIdNotAValidUuid() {
        SolutionAttemptRequestDTO dto = validDto();
        dto.setPlayerId("not-a-uuid");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenTabuWordIdMissing() {
        SolutionAttemptRequestDTO dto = validDto();
        dto.setTabuWordId(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenPromptBlank() {
        SolutionAttemptRequestDTO dto = validDto();
        dto.setPrompt(" ");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void playerIdAsUuidAndTabuWordIdAsUuidParseTheIds() {
        UUID playerId = UUID.randomUUID();
        UUID tabuWordId = UUID.randomUUID();
        SolutionAttemptRequestDTO dto = validDto();
        dto.setPlayerId(playerId.toString());
        dto.setTabuWordId(tabuWordId.toString());

        assertEquals(playerId, dto.playerIdAsUuid());
        assertEquals(tabuWordId, dto.tabuWordIdAsUuid());
    }
}
