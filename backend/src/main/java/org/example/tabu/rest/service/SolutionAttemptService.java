package org.example.tabu.rest.service;

import org.example.tabu.ai.PromptValidator;
import org.example.tabu.ai.TabuAI;
import org.example.tabu.dao.PlayerDao;
import org.example.tabu.dao.SolutionAttemptDao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.dao.SolutionAttemptDaoImpl;
import org.example.tabu.model.Player;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Orchestrates {@code POST /solutionattempts}: validates the prompt doesn't cheat, checks the
 * attempts cap, asks {@link TabuAI} for a response, decides whether the round was solved, and
 * persists the attempt. Nothing is persisted (and no attempt is consumed) for a rejected
 * cheating prompt or an {@code AiException} - only a successful AI call results in a stored row.
 */
public class SolutionAttemptService {

    private final SolutionAttemptDao solutionAttemptDao;
    private final TabuWordDao tabuWordDao;
    private final PlayerDao playerDao;
    private final TabuAI tabuAI;
    private final PromptValidator promptValidator;

    public SolutionAttemptService(SolutionAttemptDao solutionAttemptDao, TabuWordDao tabuWordDao,
                                   PlayerDao playerDao, TabuAI tabuAI, PromptValidator promptValidator) {
        this.solutionAttemptDao = solutionAttemptDao;
        this.tabuWordDao = tabuWordDao;
        this.playerDao = playerDao;
        this.tabuAI = tabuAI;
        this.promptValidator = promptValidator;
    }

    public SolutionAttempt submit(UUID playerId, UUID tabuWordId, String prompt) {
        Player player = playerDao.findById(playerId)
                .orElseThrow(() -> new ValidationException("Player " + playerId + " does not exist"));
        TabuWord tabuWord = tabuWordDao.findById(tabuWordId)
                .orElseThrow(() -> new ValidationException("TabuWord " + tabuWordId + " does not exist"));

        if (!promptValidator.isValid(prompt, tabuWord.word(), tabuWord.forbiddenWords())) {
            throw new ValidationException("Prompt contains the target word or a forbidden word");
        }

        int existingAttempts = solutionAttemptDao.countAttempts(playerId, tabuWordId);
        if (existingAttempts >= SolutionAttemptDaoImpl.MAX_ATTEMPTS_PER_TABU_WORD) {
            throw new org.example.tabu.exception.BusinessRuleViolationException(
                    "Player " + playerId + " already submitted " + SolutionAttemptDaoImpl.MAX_ATTEMPTS_PER_TABU_WORD
                            + " attempts for tabu word " + tabuWordId);
        }

        String aiResponse = tabuAI.sendPlayerPrompt(prompt);
        boolean solved = aiGuessedTheWord(aiResponse, tabuWord.word());

        SolutionAttempt toCreate = new SolutionAttempt(UUID.randomUUID(), solved, LocalDateTime.now(),
                prompt, aiResponse, player, tabuWord);
        return solutionAttemptDao.create(toCreate);
    }

    private boolean aiGuessedTheWord(String aiResponse, String targetWord) {
        if (aiResponse == null || targetWord == null || targetWord.isBlank()) {
            return false;
        }
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(targetWord.trim()) + "\\b", Pattern.CASE_INSENSITIVE);
        return pattern.matcher(aiResponse).find();
    }
}
