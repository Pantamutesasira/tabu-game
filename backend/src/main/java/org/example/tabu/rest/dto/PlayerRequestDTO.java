package org.example.tabu.rest.dto;

import java.util.UUID;

/** Shared request body shape for {@code POST /players} and {@code PUT /players}. */
public class PlayerRequestDTO {

    private String id;
    private String name;

    public PlayerRequestDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /** {@code id} is optional on create: the server generates one if absent. */
    public void validateForCreate() {
        DtoValidation.requireNonBlank(name, "name");
        DtoValidation.optionalUuid(id, "id");
    }

    /** {@code id} is required on update: it identifies which player to update. */
    public void validateForUpdate() {
        DtoValidation.requireUuid(id, "id");
        DtoValidation.requireNonBlank(name, "name");
    }

    public UUID idAsUuid() {
        return id == null ? null : UUID.fromString(id);
    }
}
