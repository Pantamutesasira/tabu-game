package org.example.tabu.rest.service;

import org.example.tabu.ai.TabuAI;
import org.example.tabu.ai.TabuTaskDTO;
import org.example.tabu.dao.Dao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.exception.AiException;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Orchestrates {@code POST /rounds}: creates the round, asks {@link TabuAI} for its cards,
 * and persists them. On AI failure, the just-created round is deleted again (no cross-DAO
 * transaction exists in this codebase, so a compensating delete is used instead).
 */
public class RoundCreationService {

    public static final int TABU_CARDS_PER_ROUND = 5;

    private final Dao<Round> roundDao;
    private final TabuWordDao tabuWordDao;
    private final Dao<Player> playerDao;
    private final TabuAI tabuAI;
    private final int cardsPerRound;

    public RoundCreationService(Dao<Round> roundDao, TabuWordDao tabuWordDao, Dao<Player> playerDao,
                                 TabuAI tabuAI, int cardsPerRound) {
        this.roundDao = roundDao;
        this.tabuWordDao = tabuWordDao;
        this.playerDao = playerDao;
        this.tabuAI = tabuAI;
        this.cardsPerRound = cardsPerRound;
    }

    public record RoundCreationResult(Round round, List<TabuWord> tabuWords) {
    }

    public RoundCreationResult createRoundWithGeneratedWords(UUID creatorId, Round.Difficulty difficulty) {
        Player creator = playerDao.findById(creatorId)
                .orElseThrow(() -> new BusinessRuleViolationException("Player " + creatorId + " does not exist"));

        Round created = roundDao.create(new Round(UUID.randomUUID(), LocalDateTime.now(), creator, difficulty, false));

        List<TabuTaskDTO> tasks;
        try {
            tasks = tabuAI.generateTabuTasks(cardsPerRound, difficulty);
        } catch (AiException e) {
            roundDao.delete(created.id());
            throw e;
        }

        List<TabuWord> tabuWords = new ArrayList<>();
        for (int i = 0; i < tasks.size(); i++) {
            TabuTaskDTO task = tasks.get(i);
            TabuWord word = new TabuWord(UUID.randomUUID(), task.word(), task.forbiddenWords(), i, created);
            tabuWords.add(tabuWordDao.create(word));
        }

        return new RoundCreationResult(created, tabuWords);
    }
}
