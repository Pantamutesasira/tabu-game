package org.example.tabu.rest.dto;

import org.example.tabu.model.Player;

import java.util.UUID;

/** Shared request body shape for {@code POST /players} and {@code PUT /players}. */
public record PlayerRequestDTO(UUID id, String name) {

    /** {@code id} is optional on create: the server generates one if absent. */
    public void validateForCreate() {
        DtoValidation.requireNonBlank(name, "name");
    }

    /** {@code id} is required on update: it identifies which player to update. */
    public void validateForUpdate() {
        DtoValidation.requireNonNull(id, "id");
        DtoValidation.requireNonBlank(name, "name");
    }

    public Player toDomain() {
        return new Player(id != null ? id : UUID.randomUUID(), name);
    }
}
