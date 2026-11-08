package org.example.tabu.rest.dto;

import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TabuWordRequestDTOTest {

    private TabuWordRequestDTO validDto() {
        TabuWordRequestDTO dto = new TabuWordRequestDTO();
        dto.setWord("Elephant");
        dto.setForbiddenWords(Arrays.asList("Trunk", "Grey", "Africa", "Zoo", "Tusk"));
        dto.setRoundIndex(0);
        dto.setRoundId(UUID.randomUUID().toString());
        return dto;
    }

    @Test
    void validateForCreatePassesWithValidBody() {
        assertDoesNotThrow(validDto()::validateForCreate);
    }

    @Test
    void validateForCreatePassesWithAnySizedForbiddenWordsList() {
        TabuWordRequestDTO dto = validDto();
        dto.setForbiddenWords(List.of("only-one"));

        assertDoesNotThrow(dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenWordBlank() {
        TabuWordRequestDTO dto = validDto();
        dto.setWord(" ");

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenForbiddenWordsNull() {
        TabuWordRequestDTO dto = validDto();
        dto.setForbiddenWords(null);

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenForbiddenWordsEmpty() {
        TabuWordRequestDTO dto = validDto();
        dto.setForbiddenWords(new ArrayList<>());

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenForbiddenWordsContainsBlankEntry() {
        TabuWordRequestDTO dto = validDto();
        dto.setForbiddenWords(Arrays.asList("Trunk", " "));

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenRoundIndexNegative() {
        TabuWordRequestDTO dto = validDto();
        dto.setRoundIndex(-1);

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenRoundIdMissing() {
        TabuWordRequestDTO dto = validDto();
        dto.setRoundId(null);

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreatePassesWithValidOptionalId() {
        TabuWordRequestDTO dto = validDto();
        dto.setId(UUID.randomUUID().toString());

        assertDoesNotThrow(dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenIdNotAValidUuid() {
        TabuWordRequestDTO dto = validDto();
        dto.setId("not-a-uuid");

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForUpdateThrowsWhenIdMissing() {
        TabuWordRequestDTO dto = validDto();

        assertThrows(ValidationException.class, dto::validateForUpdate);
    }

    @Test
    void validateForUpdatePassesWithValidId() {
        TabuWordRequestDTO dto = validDto();
        dto.setId(UUID.randomUUID().toString());

        assertDoesNotThrow(dto::validateForUpdate);
    }

    @Test
    void idAsUuidReturnsNullWhenNotSet() {
        TabuWordRequestDTO dto = validDto();

        assertNull(dto.idAsUuid());
    }

    @Test
    void roundIdAsUuidParsesRoundId() {
        UUID roundId = UUID.randomUUID();
        TabuWordRequestDTO dto = validDto();
        dto.setRoundId(roundId.toString());

        assertEquals(roundId, dto.roundIdAsUuid());
    }
}
