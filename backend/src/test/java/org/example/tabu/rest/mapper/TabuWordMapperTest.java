package org.example.tabu.rest.mapper;

import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.TabuWordRequestDTO;
import org.example.tabu.rest.dto.TabuWordResponseDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TabuWordMapperTest {

    @Test
    void toDomainUsesProvidedId() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.EASY, false);
        UUID id = UUID.randomUUID();
        TabuWordRequestDTO dto = new TabuWordRequestDTO();
        dto.setId(id.toString());
        dto.setWord("Elephant");
        dto.setForbiddenWords(List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"));
        dto.setRoundIndex(2);
        dto.setRoundId(round.id().toString());

        TabuWord word = TabuWordMapper.toDomain(dto, round);

        assertEquals(id, word.id());
        assertEquals("Elephant", word.word());
        assertEquals(List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), word.forbiddenWords());
        assertEquals(2, word.roundIndex());
        assertEquals(round, word.round());
    }

    @Test
    void toDomainGeneratesIdWhenAbsent() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.EASY, false);
        TabuWordRequestDTO dto = new TabuWordRequestDTO();
        dto.setWord("Lion");
        dto.setForbiddenWords(List.of("Mane", "Roar", "Africa", "King", "Cat"));
        dto.setRoundIndex(0);
        dto.setRoundId(round.id().toString());

        TabuWord word = TabuWordMapper.toDomain(dto, round);

        assertNotNull(word.id());
    }

    @Test
    void toResponseDTORoundTripsFields() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.EASY, false);
        TabuWord word = new TabuWord(UUID.randomUUID(), "Elephant", List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), 1, round);

        TabuWordResponseDTO dto = TabuWordMapper.toResponseDTO(word);

        assertEquals(word.id().toString(), dto.getId());
        assertEquals("Elephant", dto.getWord());
        assertEquals(word.forbiddenWords(), dto.getForbiddenWords());
        assertEquals(1, dto.getRoundIndex());
        assertEquals(round.id().toString(), dto.getRoundId());
    }
}
