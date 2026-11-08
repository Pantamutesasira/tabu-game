package org.example.tabu.rest.dto;

import java.util.UUID;

/** {@code POST /solutionattempts} request body. {@code solved}/{@code aiResponse} are always server-set. */
public class SolutionAttemptRequestDTO {

    private String playerId;
    private String tabuWordId;
    private String prompt;

    public SolutionAttemptRequestDTO() {
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getTabuWordId() {
        return tabuWordId;
    }

    public void setTabuWordId(String tabuWordId) {
        this.tabuWordId = tabuWordId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public void validate() {
        DtoValidation.requireUuid(playerId, "playerId");
        DtoValidation.requireUuid(tabuWordId, "tabuWordId");
        DtoValidation.requireNonBlank(prompt, "prompt");
    }

    public UUID playerIdAsUuid() {
        return UUID.fromString(playerId);
    }

    public UUID tabuWordIdAsUuid() {
        return UUID.fromString(tabuWordId);
    }
}
