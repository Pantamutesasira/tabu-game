package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;
import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoundCreateRequestDTOTest {

    private RoundCreateRequestDTO validDto() {
        RoundCreateRequestDTO dto = new RoundCreateRequestDTO();
        dto.setCreatorId(UUID.randomUUID().toString());
        dto.setDifficulty("EASY");
        return dto;
    }

    @Test
    void validatePassesWithValidCreatorAndDifficulty() {
        assertDoesNotThrow(validDto()::validate);
    }

    @Test
    void validateThrowsWhenCreatorIdMissing() {
        RoundCreateRequestDTO dto = validDto();
        dto.setCreatorId(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenCreatorIdNotAValidUuid() {
        RoundCreateRequestDTO dto = validDto();
        dto.setCreatorId("not-a-uuid");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenDifficultyMissing() {
        RoundCreateRequestDTO dto = validDto();
        dto.setDifficulty(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenDifficultyIsLowercase() {
        RoundCreateRequestDTO dto = validDto();
        dto.setDifficulty("easy");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenDifficultyIsUnknown() {
        RoundCreateRequestDTO dto = validDto();
        dto.setDifficulty("IMPOSSIBLE");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void creatorIdAsUuidParsesTheId() {
        UUID id = UUID.randomUUID();
        RoundCreateRequestDTO dto = validDto();
        dto.setCreatorId(id.toString());

        assertEquals(id, dto.creatorIdAsUuid());
    }

    @Test
    void difficultyAsEnumParsesTheDifficulty() {
        RoundCreateRequestDTO dto = validDto();
        dto.setDifficulty("HARD");

        assertEquals(Round.Difficulty.HARD, dto.difficultyAsEnum());
    }
}
