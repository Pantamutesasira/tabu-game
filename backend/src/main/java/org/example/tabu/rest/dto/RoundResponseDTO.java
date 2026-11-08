package org.example.tabu.rest.dto;

/** {@code GET/PUT /rounds} response shape — excludes tabu words. */
public class RoundResponseDTO {

    private String id;
    private String createdAt;
    private String creatorId;
    private String difficulty;
    private boolean active;

    public RoundResponseDTO() {
    }

    public RoundResponseDTO(String id, String createdAt, String creatorId, String difficulty, boolean active) {
        this.id = id;
        this.createdAt = createdAt;
        this.creatorId = creatorId;
        this.difficulty = difficulty;
        this.active = active;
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
}
