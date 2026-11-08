package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;
import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoundUpdateRequestDTOTest {

    private RoundUpdateRequestDTO validDto() {
        RoundUpdateRequestDTO dto = new RoundUpdateRequestDTO();
        dto.setId(UUID.randomUUID().toString());
        dto.setCreatedAt(LocalDateTime.now().toString());
        dto.setCreatorId(UUID.randomUUID().toString());
        dto.setDifficulty("MIDDLE");
        dto.setActive(true);
        return dto;
    }

    @Test
    void validatePassesWithFullyPopulatedDto() {
        assertDoesNotThrow(validDto()::validate);
    }

    @Test
    void validatePassesWithNullCreatorId() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setCreatorId(null);

        assertDoesNotThrow(dto::validate);
    }

    @Test
    void validateThrowsWhenIdMissing() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setId(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenIdNotAValidUuid() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setId("not-a-uuid");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenCreatedAtMissing() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setCreatedAt(null);

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenCreatedAtNotParseable() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setCreatedAt("not-a-date");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenCreatorIdNotAValidUuid() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setCreatorId("not-a-uuid");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void validateThrowsWhenDifficultyInvalid() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setDifficulty("NOPE");

        assertThrows(ValidationException.class, dto::validate);
    }

    @Test
    void creatorIdAsUuidReturnsNullWhenNotSet() {
        RoundUpdateRequestDTO dto = validDto();
        dto.setCreatorId(null);

        assertNull(dto.creatorIdAsUuid());
    }

    @Test
    void accessorsRoundTripAllFields() {
        LocalDateTime now = LocalDateTime.now();
        UUID id = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        RoundUpdateRequestDTO dto = new RoundUpdateRequestDTO();
        dto.setId(id.toString());
        dto.setCreatedAt(now.toString());
        dto.setCreatorId(creatorId.toString());
        dto.setDifficulty("HARD");
        dto.setActive(true);

        assertEquals(id, dto.idAsUuid());
        assertEquals(now, dto.createdAtAsLocalDateTime());
        assertEquals(creatorId, dto.creatorIdAsUuid());
        assertEquals(Round.Difficulty.HARD, dto.difficultyAsEnum());
        assertEquals(id.toString(), dto.getId());
        assertEquals(creatorId.toString(), dto.getCreatorId());
        assertEquals("HARD", dto.getDifficulty());
        assertEquals(now.toString(), dto.getCreatedAt());
        assertEquals(true, dto.isActive());
    }
}
