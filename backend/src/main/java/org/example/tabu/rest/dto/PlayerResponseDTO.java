package org.example.tabu.rest.dto;

import org.example.tabu.model.Player;

import java.util.UUID;

public record PlayerResponseDTO(UUID id, String name) {

    public static PlayerResponseDTO from(Player player) {
        return new PlayerResponseDTO(player.id(), player.name());
    }
}
