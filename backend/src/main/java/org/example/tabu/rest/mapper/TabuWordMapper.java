package org.example.tabu.rest.mapper;

import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.TabuWordRequestDTO;
import org.example.tabu.rest.dto.TabuWordResponseDTO;

import java.util.UUID;

public final class TabuWordMapper {

    private TabuWordMapper() {
    }

    public static TabuWord toDomain(TabuWordRequestDTO dto, Round round) {
        UUID id = dto.idAsUuid() != null ? dto.idAsUuid() : UUID.randomUUID();
        return new TabuWord(id, dto.getWord(), dto.getForbiddenWords(), dto.getRoundIndex(), round);
    }

    public static TabuWordResponseDTO toResponseDTO(TabuWord tabuWord) {
        return new TabuWordResponseDTO(
                tabuWord.id().toString(),
                tabuWord.word(),
                tabuWord.forbiddenWords(),
                tabuWord.roundIndex(),
                tabuWord.round().id().toString());
    }
}
