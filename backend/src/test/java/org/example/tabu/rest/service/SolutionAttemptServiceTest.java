package org.example.tabu.rest.service;

import org.example.tabu.ai.PromptValidator;
import org.example.tabu.ai.TabuAI;
import org.example.tabu.dao.Dao;
import org.example.tabu.dao.SolutionAttemptDao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolutionAttemptServiceTest {

    @Mock
    private SolutionAttemptDao solutionAttemptDao;
    @Mock
    private TabuWordDao tabuWordDao;
    @Mock
    private Dao<Player> playerDao;
    @Mock
    private TabuAI tabuAI;

    private final PromptValidator promptValidator = new PromptValidator();

    private SolutionAttemptService service() {
        return new SolutionAttemptService(solutionAttemptDao, tabuWordDao, playerDao, tabuAI, promptValidator);
    }

    private Player player() {
        return new Player(UUID.randomUUID(), "Alice");
    }

    private TabuWord tabuWord() {
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), null, Round.Difficulty.EASY, true);
        return new TabuWord(UUID.randomUUID(), "Elephant", List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), 0, round);
    }

    @Test
    void submitMarksSolvedWhenAiResponseContainsTargetWord() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id())).thenReturn(0);
        when(tabuAI.sendPlayerPrompt("describe it")).thenReturn("I think it's an Elephant!");
        when(solutionAttemptDao.create(any(SolutionAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        SolutionAttempt result = service().submit(player.id(), tabuWord.id(), "describe it");

        assertTrue(result.solved());
        ArgumentCaptor<SolutionAttempt> captor = ArgumentCaptor.forClass(SolutionAttempt.class);
        verify(solutionAttemptDao).create(captor.capture());
        assertTrue(captor.getValue().solved());
    }

    @Test
    void submitMarksSolvedWhenAiResponseUsesPluralOfTargetWord() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id())).thenReturn(0);
        when(tabuAI.sendPlayerPrompt("describe it")).thenReturn("Elephants");
        when(solutionAttemptDao.create(any(SolutionAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        assertTrue(service().submit(player.id(), tabuWord.id(), "describe it").solved());
    }

    @Test
    void submitRejectsWithPlayerFriendlyMessageWhenAttemptsAreUsedUp() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id())).thenReturn(4);

        RuntimeException e = assertThrows(org.example.tabu.exception.BusinessRuleViolationException.class,
                () -> service().submit(player.id(), tabuWord.id(), "describe it"));

        assertFalse(e.getMessage().contains(player.id().toString()));
        verifyNoInteractions(tabuAI);
    }

    @Test
    void submitMarksNotSolvedWhenAiResponseDoesNotContainTargetWord() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id())).thenReturn(0);
        when(tabuAI.sendPlayerPrompt("describe it")).thenReturn("I have no idea what that is");
        when(solutionAttemptDao.create(any(SolutionAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        SolutionAttempt result = service().submit(player.id(), tabuWord.id(), "describe it");

        assertFalse(result.solved());
    }

    @Test
    void submitStoresCheatingPromptAsFailedAttemptWithRuleHintWithoutCallingAi() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id())).thenReturn(0);
        when(solutionAttemptDao.create(any(SolutionAttempt.class))).thenAnswer(inv -> inv.getArgument(0));

        SolutionAttempt result = service().submit(player.id(), tabuWord.id(), "The answer is Elephant");

        assertFalse(result.solved());
        assertTrue(result.aiResponse().contains(tabuWord.word()));
        assertEquals("The answer is Elephant", result.prompt());
        verifyNoInteractions(tabuAI);
    }

    @Test
    void submitRejectsInvalidPromptWhenItWouldBeTheFifthAttempt() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id()))
                .thenReturn(SolutionAttemptDao.MAX_ATTEMPTS_PER_TABU_WORD);

        SolutionAttemptService service = service();
        assertThrows(BusinessRuleViolationException.class,
                () -> service.submit(player.id(), tabuWord.id(), "The answer is Elephant"));

        verify(solutionAttemptDao, never()).create(any());
    }

    @Test
    void submitThrowsBusinessRuleViolationWhenPlayerDoesNotExist() {
        UUID playerId = UUID.randomUUID();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(playerId)).thenReturn(Optional.empty());

        SolutionAttemptService service = service();
        assertThrows(BusinessRuleViolationException.class, () -> service.submit(playerId, tabuWord.id(), "describe it"));

        verifyNoInteractions(tabuAI);
    }

    @Test
    void submitThrowsBusinessRuleViolationWhenTabuWordDoesNotExist() {
        Player player = player();
        UUID tabuWordId = UUID.randomUUID();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWordId)).thenReturn(Optional.empty());

        SolutionAttemptService service = service();
        assertThrows(BusinessRuleViolationException.class, () -> service.submit(player.id(), tabuWordId, "describe it"));

        verifyNoInteractions(tabuAI);
    }

    @Test
    void submitThrowsBusinessRuleViolationWhenAttemptsCapReachedWithoutCallingAi() {
        Player player = player();
        TabuWord tabuWord = tabuWord();
        when(playerDao.findById(player.id())).thenReturn(Optional.of(player));
        when(tabuWordDao.findById(tabuWord.id())).thenReturn(Optional.of(tabuWord));
        when(solutionAttemptDao.countAttempts(player.id(), tabuWord.id()))
                .thenReturn(SolutionAttemptDao.MAX_ATTEMPTS_PER_TABU_WORD);

        SolutionAttemptService service = service();
        assertThrows(BusinessRuleViolationException.class,
                () -> service.submit(player.id(), tabuWord.id(), "describe it"));

        verifyNoInteractions(tabuAI);
        verify(solutionAttemptDao, never()).create(any());
    }
}
