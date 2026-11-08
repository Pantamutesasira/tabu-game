package org.example.tabu.rest.mapper;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.RoundResponseDTO;
import org.example.tabu.rest.dto.RoundUpdateRequestDTO;
import org.example.tabu.rest.dto.RoundWithWordsResponseDTO;

import java.util.List;

public final class RoundMapper {

    private RoundMapper() {
    }

    public static Round toDomain(RoundUpdateRequestDTO dto, Player creator) {
        return new Round(dto.idAsUuid(), dto.createdAtAsLocalDateTime(), creator, dto.difficultyAsEnum(), dto.isActive());
    }

    public static RoundResponseDTO toResponseDTO(Round round) {
        return new RoundResponseDTO(
                round.id().toString(),
                round.createdAt().toString(),
                round.creator() != null ? round.creator().id().toString() : null,
                round.difficulty().name(),
                round.active());
    }

    public static RoundWithWordsResponseDTO toResponseDTOWithWords(Round round, List<TabuWord> tabuWords) {
        return new RoundWithWordsResponseDTO(
                round.id().toString(),
                round.createdAt().toString(),
                round.creator() != null ? round.creator().id().toString() : null,
                round.difficulty().name(),
                round.active(),
                tabuWords.stream().map(TabuWordMapper::toResponseDTO).toList());
    }
}
