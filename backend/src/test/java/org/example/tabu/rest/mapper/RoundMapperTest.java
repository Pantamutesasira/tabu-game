package org.example.tabu.rest.mapper;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.RoundResponseDTO;
import org.example.tabu.rest.dto.RoundUpdateRequestDTO;
import org.example.tabu.rest.dto.RoundWithWordsResponseDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RoundMapperTest {

    @Test
    void toDomainBuildsRoundFromUpdateRequestWithCreator() {
        Player creator = new Player(UUID.randomUUID(), "Alice");
        RoundUpdateRequestDTO dto = new RoundUpdateRequestDTO();
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now();
        dto.setId(id.toString());
        dto.setCreatedAt(createdAt.toString());
        dto.setCreatorId(creator.id().toString());
        dto.setDifficulty("EASY");
        dto.setActive(true);

        Round round = RoundMapper.toDomain(dto, creator);

        assertEquals(id, round.id());
        assertEquals(createdAt, round.createdAt());
        assertEquals(creator, round.creator());
        assertEquals(Round.Difficulty.EASY, round.difficulty());
        assertEquals(true, round.active());
    }

    @Test
    void toResponseDTOIncludesCreatorId() {
        Player creator = new Player(UUID.randomUUID(), "Alice");
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), creator, Round.Difficulty.MIDDLE, false);

        RoundResponseDTO dto = RoundMapper.toResponseDTO(round);

        assertEquals(round.id().toString(), dto.getId());
        assertEquals(round.createdAt().toString(), dto.getCreatedAt());
        assertEquals(creator.id().toString(), dto.getCreatorId());
        assertEquals("MIDDLE", dto.getDifficulty());
        assertEquals(false, dto.isActive());
    }

    @Test
    void toResponseDTOHandlesNullCreator() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.HARD, true);

        RoundResponseDTO dto = RoundMapper.toResponseDTO(round);

        assertNull(dto.getCreatorId());
    }

    @Test
    void toResponseDTOWithWordsNestsTabuWords() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.HARD, false);
        TabuWord word1 = new TabuWord(UUID.randomUUID(), "A", List.of("1", "2", "3", "4", "5"), 0, round);
        TabuWord word2 = new TabuWord(UUID.randomUUID(), "B", List.of("1", "2", "3", "4", "5"), 1, round);

        RoundWithWordsResponseDTO dto = RoundMapper.toResponseDTOWithWords(round, List.of(word1, word2));

        assertEquals(round.id().toString(), dto.getId());
        assertEquals(2, dto.getTabuWords().size());
        assertEquals("A", dto.getTabuWords().get(0).getWord());
        assertEquals("B", dto.getTabuWords().get(1).getWord());
    }
}
