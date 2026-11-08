package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.SolutionAttemptDao;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.rest.dto.SolutionAttemptRequestDTO;
import org.example.tabu.rest.mapper.SolutionAttemptMapper;
import org.example.tabu.rest.service.SolutionAttemptService;

import java.util.UUID;

public class SolutionAttemptHandler {

    private final SolutionAttemptService solutionAttemptService;
    private final SolutionAttemptDao solutionAttemptDao;

    public SolutionAttemptHandler(SolutionAttemptService solutionAttemptService, SolutionAttemptDao solutionAttemptDao) {
        this.solutionAttemptService = solutionAttemptService;
        this.solutionAttemptDao = solutionAttemptDao;
    }

    public void register(JavalinDefaultRoutingApi routes) {
        routes.post("/solutionattempts", this::create);
        routes.get("/solutionattempts", this::list);
    }

    private void create(Context ctx) {
        SolutionAttemptRequestDTO dto = ctx.bodyAsClass(SolutionAttemptRequestDTO.class);
        dto.validate();
        SolutionAttempt created = solutionAttemptService.submit(dto.playerIdAsUuid(), dto.tabuWordIdAsUuid(), dto.getPrompt());
        ctx.status(201).json(SolutionAttemptMapper.toResponseDTO(created));
    }

    private void list(Context ctx) {
        UUID playerId = RestUtils.queryUuid(ctx, "player");
        UUID roundId = RestUtils.queryUuid(ctx, "round");
        ctx.json(solutionAttemptDao.findByFilter(playerId, roundId).stream().map(SolutionAttemptMapper::toResponseDTO).toList());
    }
}
