package org.example.tabu.rest.dto;

import java.util.List;

public class TabuWordResponseDTO {

    private String id;
    private String word;
    private List<String> forbiddenWords;
    private int roundIndex;
    private String roundId;

    public TabuWordResponseDTO() {
    }

    public TabuWordResponseDTO(String id, String word, List<String> forbiddenWords, int roundIndex, String roundId) {
        this.id = id;
        this.word = word;
        this.forbiddenWords = forbiddenWords;
        this.roundIndex = roundIndex;
        this.roundId = roundId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public List<String> getForbiddenWords() {
        return forbiddenWords;
    }

    public void setForbiddenWords(List<String> forbiddenWords) {
        this.forbiddenWords = forbiddenWords;
    }

    public int getRoundIndex() {
        return roundIndex;
    }

    public void setRoundIndex(int roundIndex) {
        this.roundIndex = roundIndex;
    }

    public String getRoundId() {
        return roundId;
    }

    public void setRoundId(String roundId) {
        this.roundId = roundId;
    }
}
