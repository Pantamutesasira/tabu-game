package org.example.tabu.rest.dto;

import java.util.List;

/** {@code POST /rounds} response shape only — the single endpoint that nests tabu words. */
public class RoundWithWordsResponseDTO extends RoundResponseDTO {

    private List<TabuWordResponseDTO> tabuWords;

    public RoundWithWordsResponseDTO() {
    }

    public RoundWithWordsResponseDTO(String id, String createdAt, String creatorId, String difficulty, boolean active,
                                      List<TabuWordResponseDTO> tabuWords) {
        super(id, createdAt, creatorId, difficulty, active);
        this.tabuWords = tabuWords;
    }

    public List<TabuWordResponseDTO> getTabuWords() {
        return tabuWords;
    }

    public void setTabuWords(List<TabuWordResponseDTO> tabuWords) {
        this.tabuWords = tabuWords;
    }
}
