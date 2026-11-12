package org.example.tabu.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;

import java.util.List;
import java.util.UUID;

/**
 * Round response. {@code tabuWords} is only filled by {@code POST /rounds}; it is omitted from the
 * JSON everywhere else, so {@code GET}/{@code PUT} responses exclude the tabu words as specified.
 */
public record RoundResponseDTO(UUID id, String createdAt, UUID creatorId, Round.Difficulty difficulty, boolean active,
                               @JsonInclude(JsonInclude.Include.NON_NULL) List<TabuWordResponseDTO> tabuWords) {

    public static RoundResponseDTO from(Round round) {
        return from(round, null);
    }

    public static RoundResponseDTO from(Round round, List<TabuWord> tabuWords) {
        return new RoundResponseDTO(
                round.id(),
                round.createdAt().toString(),
                round.creator() != null ? round.creator().id() : null,
                round.difficulty(),
                round.active(),
                tabuWords == null ? null : tabuWords.stream().map(TabuWordResponseDTO::from).toList());
    }
}
