package org.example.tabu.rest.dto;

import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;

import java.util.List;
import java.util.UUID;

/** Shared request body shape for {@code POST /tabuwords} and {@code PUT /tabuwords}. */
public record TabuWordRequestDTO(UUID id, String word, List<String> forbiddenWords, int roundIndex, UUID roundId) {

    /** {@code id} is optional on create: the server generates one if absent. */
    public void validateForCreate() {
        validateCommon();
    }

    /** {@code id} is required on update: it identifies which tabu word to update. */
    public void validateForUpdate() {
        DtoValidation.requireNonNull(id, "id");
        validateCommon();
    }

    private void validateCommon() {
        DtoValidation.requireNonBlank(word, "word");
        if (forbiddenWords == null || forbiddenWords.isEmpty()) {
            throw new BusinessRuleViolationException("forbiddenWords must be a non-empty list");
        }
        for (String forbiddenWord : forbiddenWords) {
            if (forbiddenWord == null || forbiddenWord.isBlank()) {
                throw new BusinessRuleViolationException("forbiddenWords must not contain blank entries");
            }
        }
        if (roundIndex < 0) {
            throw new BusinessRuleViolationException("roundIndex must not be negative");
        }
        DtoValidation.requireNonNull(roundId, "roundId");
    }

    public TabuWord toDomain(Round round) {
        return new TabuWord(id != null ? id : UUID.randomUUID(), word, forbiddenWords, roundIndex, round);
    }
}
