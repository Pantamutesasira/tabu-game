package org.example.tabu.rest.dto;

import org.example.tabu.rest.exception.ValidationException;

import java.util.List;
import java.util.UUID;

/** Shared request body shape for {@code POST /tabuwords} and {@code PUT /tabuwords}. */
public class TabuWordRequestDTO {

    private String id;
    private String word;
    private List<String> forbiddenWords;
    private int roundIndex;
    private String roundId;

    public TabuWordRequestDTO() {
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

    /** {@code id} is optional on create: the server generates one if absent. */
    public void validateForCreate() {
        DtoValidation.optionalUuid(id, "id");
        validateCommon();
    }

    /** {@code id} is required on update: it identifies which tabu word to update. */
    public void validateForUpdate() {
        DtoValidation.requireUuid(id, "id");
        validateCommon();
    }

    private void validateCommon() {
        DtoValidation.requireNonBlank(word, "word");
        if (forbiddenWords == null || forbiddenWords.isEmpty()) {
            throw new ValidationException("forbiddenWords must be a non-empty list");
        }
        for (String forbiddenWord : forbiddenWords) {
            if (forbiddenWord == null || forbiddenWord.isBlank()) {
                throw new ValidationException("forbiddenWords must not contain blank entries");
            }
        }
        if (roundIndex < 0) {
            throw new ValidationException("roundIndex must not be negative");
        }
        DtoValidation.requireUuid(roundId, "roundId");
    }

    public UUID idAsUuid() {
        return id == null ? null : UUID.fromString(id);
    }

    public UUID roundIdAsUuid() {
        return UUID.fromString(roundId);
    }
}
