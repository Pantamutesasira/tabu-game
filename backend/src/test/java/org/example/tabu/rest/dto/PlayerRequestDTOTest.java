package org.example.tabu.rest.dto;

import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerRequestDTOTest {

    @Test
    void validateForCreatePassesWithOnlyName() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setName("Alice");

        assertDoesNotThrow(dto::validateForCreate);
    }

    @Test
    void validateForCreatePassesWithValidIdAndName() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId(UUID.randomUUID().toString());
        dto.setName("Alice");

        assertDoesNotThrow(dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenNameBlank() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setName("  ");

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenNameNull() {
        PlayerRequestDTO dto = new PlayerRequestDTO();

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForCreateThrowsWhenIdNotAValidUuid() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId("not-a-uuid");
        dto.setName("Alice");

        assertThrows(ValidationException.class, dto::validateForCreate);
    }

    @Test
    void validateForUpdatePassesWithValidIdAndName() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId(UUID.randomUUID().toString());
        dto.setName("Alice");

        assertDoesNotThrow(dto::validateForUpdate);
    }

    @Test
    void validateForUpdateThrowsWhenIdMissing() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setName("Alice");

        assertThrows(ValidationException.class, dto::validateForUpdate);
    }

    @Test
    void validateForUpdateThrowsWhenNameBlank() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId(UUID.randomUUID().toString());
        dto.setName("");

        assertThrows(ValidationException.class, dto::validateForUpdate);
    }

    @Test
    void idAsUuidReturnsNullWhenIdNotSet() {
        PlayerRequestDTO dto = new PlayerRequestDTO();

        assertNull(dto.idAsUuid());
    }

    @Test
    void idAsUuidParsesSetId() {
        UUID id = UUID.randomUUID();
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId(id.toString());

        assertEquals(id, dto.idAsUuid());
    }
}
