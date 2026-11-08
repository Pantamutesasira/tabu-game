package org.example.tabu.rest.dto;

public class SolutionAttemptResponseDTO {

    private String id;
    private boolean solved;
    private String submittedAt;
    private String prompt;
    private String aiResponse;
    private String playerId;
    private String tabuWordId;

    public SolutionAttemptResponseDTO() {
    }

    public SolutionAttemptResponseDTO(String id, boolean solved, String submittedAt, String prompt,
                                       String aiResponse, String playerId, String tabuWordId) {
        this.id = id;
        this.solved = solved;
        this.submittedAt = submittedAt;
        this.prompt = prompt;
        this.aiResponse = aiResponse;
        this.playerId = playerId;
        this.tabuWordId = tabuWordId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isSolved() {
        return solved;
    }

    public void setSolved(boolean solved) {
        this.solved = solved;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getAiResponse() {
        return aiResponse;
    }

    public void setAiResponse(String aiResponse) {
        this.aiResponse = aiResponse;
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
}
