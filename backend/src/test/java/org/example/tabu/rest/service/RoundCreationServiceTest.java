package org.example.tabu.rest.service;

import org.example.tabu.ai.TabuAI;
import org.example.tabu.ai.TabuTaskDTO;
import org.example.tabu.dao.PlayerDao;
import org.example.tabu.dao.RoundDao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.exception.AiException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoundCreationServiceTest {

    @Mock
    private RoundDao roundDao;
    @Mock
    private TabuWordDao tabuWordDao;
    @Mock
    private PlayerDao playerDao;
    @Mock
    private TabuAI tabuAI;

    private RoundCreationService service() {
        return new RoundCreationService(roundDao, tabuWordDao, playerDao, tabuAI, 5);
    }

    @Test
    void createRoundWithGeneratedWordsPersistsRoundAndSequentiallyIndexedWords() {
        Player creator = new Player(UUID.randomUUID(), "Alice");
        when(playerDao.findById(creator.id())).thenReturn(Optional.of(creator));

        Round createdRound = new Round(UUID.randomUUID(), LocalDateTime.now(), creator, Round.Difficulty.EASY, false);
        when(roundDao.create(any(Round.class))).thenReturn(createdRound);

        List<TabuTaskDTO> tasks = List.of(
                new TabuTaskDTO("Elephant", List.of("1", "2", "3", "4", "5")),
                new TabuTaskDTO("Lion", List.of("1", "2", "3", "4", "5")),
                new TabuTaskDTO("Tiger", List.of("1", "2", "3", "4", "5")),
                new TabuTaskDTO("Bear", List.of("1", "2", "3", "4", "5")),
                new TabuTaskDTO("Wolf", List.of("1", "2", "3", "4", "5")));
        when(tabuAI.generateTabuTasks(5, Round.Difficulty.EASY)).thenReturn(tasks);
        when(tabuWordDao.create(any(TabuWord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RoundCreationService.RoundCreationResult result = service()
                .createRoundWithGeneratedWords(creator.id(), Round.Difficulty.EASY);

        assertEquals(createdRound, result.round());
        assertEquals(5, result.tabuWords().size());

        ArgumentCaptor<TabuWord> captor = ArgumentCaptor.forClass(TabuWord.class);
        verify(tabuWordDao, org.mockito.Mockito.times(5)).create(captor.capture());
        List<TabuWord> createdWords = captor.getAllValues();
        for (int i = 0; i < createdWords.size(); i++) {
            assertEquals(i, createdWords.get(i).roundIndex());
            assertEquals(tasks.get(i).word(), createdWords.get(i).word());
        }
    }

    @Test
    void aiFailureRollsBackTheCreatedRound() {
        Player creator = new Player(UUID.randomUUID(), "Alice");
        when(playerDao.findById(creator.id())).thenReturn(Optional.of(creator));

        Round createdRound = new Round(UUID.randomUUID(), LocalDateTime.now(), creator, Round.Difficulty.HARD, false);
        when(roundDao.create(any(Round.class))).thenReturn(createdRound);

        AiException aiException = new AiException("Ollama unreachable");
        when(tabuAI.generateTabuTasks(eq(5), eq(Round.Difficulty.HARD))).thenThrow(aiException);

        RoundCreationService service = service();
        AiException thrown = assertThrows(AiException.class,
                () -> service.createRoundWithGeneratedWords(creator.id(), Round.Difficulty.HARD));

        assertEquals(aiException, thrown);
        verify(roundDao).delete(createdRound.id());
        verify(tabuWordDao, never()).create(any());
    }

    @Test
    void nonexistentCreatorThrowsValidationExceptionWithoutCreatingRound() {
        UUID creatorId = UUID.randomUUID();
        when(playerDao.findById(creatorId)).thenReturn(Optional.empty());

        RoundCreationService service = service();
        assertThrows(ValidationException.class,
                () -> service.createRoundWithGeneratedWords(creatorId, Round.Difficulty.MIDDLE));

        verify(roundDao, never()).create(any());
        verifyNoInteractions(tabuAI);
    }
}
