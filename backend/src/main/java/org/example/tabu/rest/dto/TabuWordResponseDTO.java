package org.example.tabu.rest.dto;

import org.example.tabu.model.TabuWord;

import java.util.List;
import java.util.UUID;

public record TabuWordResponseDTO(UUID id, String word, List<String> forbiddenWords, int roundIndex, UUID roundId) {

    public static TabuWordResponseDTO from(TabuWord tabuWord) {
        return new TabuWordResponseDTO(
                tabuWord.id(),
                tabuWord.word(),
                tabuWord.forbiddenWords(),
                tabuWord.roundIndex(),
                tabuWord.round().id());
    }
}
