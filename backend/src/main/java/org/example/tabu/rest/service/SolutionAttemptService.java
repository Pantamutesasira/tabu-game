package org.example.tabu.rest.service;

import org.example.tabu.ai.PromptValidator;
import org.example.tabu.ai.TabuAI;
import org.example.tabu.dao.Dao;
import org.example.tabu.dao.SolutionAttemptDao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Player;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Orchestrates {@code POST /solutionattempts}: checks the attempts cap, validates the prompt, asks
 * {@link TabuAI} for a response, decides whether the card was solved, and persists the attempt.
 * A prompt that breaks the rules is stored as a failed attempt (its {@code aiResponse} is the
 * player-facing rule hint) without calling the AI. An {@code AiException} stores nothing and
 * consumes no attempt, since the player isn't at fault.
 */
public class SolutionAttemptService {

    private final SolutionAttemptDao solutionAttemptDao;
    private final TabuWordDao tabuWordDao;
    private final Dao<Player> playerDao;
    private final TabuAI tabuAI;
    private final PromptValidator promptValidator;

    public SolutionAttemptService(SolutionAttemptDao solutionAttemptDao, TabuWordDao tabuWordDao,
                                   Dao<Player> playerDao, TabuAI tabuAI, PromptValidator promptValidator) {
        this.solutionAttemptDao = solutionAttemptDao;
        this.tabuWordDao = tabuWordDao;
        this.playerDao = playerDao;
        this.tabuAI = tabuAI;
        this.promptValidator = promptValidator;
    }

    public SolutionAttempt submit(UUID playerId, UUID tabuWordId, String prompt) {
        Player player = playerDao.findById(playerId)
                .orElseThrow(() -> new BusinessRuleViolationException("Player " + playerId + " does not exist"));
        TabuWord tabuWord = tabuWordDao.findById(tabuWordId)
                .orElseThrow(() -> new BusinessRuleViolationException("TabuWord " + tabuWordId + " does not exist"));

        int existingAttempts = solutionAttemptDao.countAttempts(playerId, tabuWordId);
        if (existingAttempts >= SolutionAttemptDao.MAX_ATTEMPTS_PER_TABU_WORD) {
            // Checked here too so an exhausted card never triggers a (slow) AI call; the DAO still enforces it.
            throw new BusinessRuleViolationException(SolutionAttemptDao.ATTEMPTS_USED_UP_MESSAGE);
        }

        // Sprint 1a flow: an invalid prompt ("Prompt gültig? Nein") is a failed attempt ("Weiterer
        // Versuch"). It is stored with the rule hint as its response and the AI is never called.
        Optional<String> violation = promptValidator.findViolation(prompt, tabuWord.word(), tabuWord.forbiddenWords());
        if (violation.isPresent()) {
            return solutionAttemptDao.create(new SolutionAttempt(UUID.randomUUID(), false, LocalDateTime.now(),
                    prompt, violation.get(), player, tabuWord));
        }

        String aiResponse = tabuAI.sendPlayerPrompt(prompt);
        boolean solved = PromptValidator.containsWord(aiResponse, tabuWord.word());

        SolutionAttempt toCreate = new SolutionAttempt(UUID.randomUUID(), solved, LocalDateTime.now(),
                prompt, aiResponse, player, tabuWord);
        return solutionAttemptDao.create(toCreate);
    }
}
