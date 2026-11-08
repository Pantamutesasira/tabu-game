package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;
import org.example.tabu.rest.exception.ValidationException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/** {@code PUT /rounds} request body: full round object, excluding tabu words. */
public class RoundUpdateRequestDTO {

    private String id;
    private String createdAt;
    private String creatorId;
    private String difficulty;
    private boolean active;

    public RoundUpdateRequestDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void validate() {
        DtoValidation.requireUuid(id, "id");
        DtoValidation.requireNonBlank(createdAt, "createdAt");
        try {
            LocalDateTime.parse(createdAt);
        } catch (DateTimeParseException e) {
            throw new ValidationException("createdAt must be a valid ISO-8601 date-time");
        }
        DtoValidation.optionalUuid(creatorId, "creatorId");
        DtoValidation.requireDifficulty(difficulty);
    }

    public UUID idAsUuid() {
        return UUID.fromString(id);
    }

    public LocalDateTime createdAtAsLocalDateTime() {
        return LocalDateTime.parse(createdAt);
    }

    public UUID creatorIdAsUuid() {
        return creatorId == null ? null : UUID.fromString(creatorId);
    }

    public Round.Difficulty difficultyAsEnum() {
        return Round.Difficulty.valueOf(difficulty);
    }
}
