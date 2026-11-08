package org.example.tabu.rest.mapper;

import org.example.tabu.model.Player;
import org.example.tabu.rest.dto.PlayerRequestDTO;
import org.example.tabu.rest.dto.PlayerResponseDTO;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PlayerMapperTest {

    @Test
    void toDomainUsesProvidedId() {
        UUID id = UUID.randomUUID();
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setId(id.toString());
        dto.setName("Alice");

        Player player = PlayerMapper.toDomain(dto);

        assertEquals(id, player.id());
        assertEquals("Alice", player.name());
    }

    @Test
    void toDomainGeneratesIdWhenAbsent() {
        PlayerRequestDTO dto = new PlayerRequestDTO();
        dto.setName("Bob");

        Player player = PlayerMapper.toDomain(dto);

        assertNotNull(player.id());
        assertEquals("Bob", player.name());
    }

    @Test
    void toResponseDTORoundTripsFields() {
        Player player = new Player(UUID.randomUUID(), "Carol");

        PlayerResponseDTO dto = PlayerMapper.toResponseDTO(player);

        assertEquals(player.id().toString(), dto.getId());
        assertEquals(player.name(), dto.getName());
    }
}
