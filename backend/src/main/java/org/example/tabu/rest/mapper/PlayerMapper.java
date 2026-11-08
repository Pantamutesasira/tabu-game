package org.example.tabu.rest.mapper;

import org.example.tabu.model.Player;
import org.example.tabu.rest.dto.PlayerRequestDTO;
import org.example.tabu.rest.dto.PlayerResponseDTO;

import java.util.UUID;

public final class PlayerMapper {

    private PlayerMapper() {
    }

    public static Player toDomain(PlayerRequestDTO dto) {
        UUID id = dto.idAsUuid() != null ? dto.idAsUuid() : UUID.randomUUID();
        return new Player(id, dto.getName());
    }

    public static PlayerResponseDTO toResponseDTO(Player player) {
        return new PlayerResponseDTO(player.id().toString(), player.name());
    }
}
