package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.Dao;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.rest.dto.RoundCreateRequestDTO;
import org.example.tabu.rest.dto.RoundResponseDTO;
import org.example.tabu.rest.dto.RoundUpdateRequestDTO;
import org.example.tabu.rest.service.RoundCreationService;

import java.util.UUID;

public class RoundHandler {

    private final Dao<Round> roundDao;
    private final Dao<Player> playerDao;
    private final RoundCreationService roundCreationService;

    public RoundHandler(Dao<Round> roundDao, Dao<Player> playerDao, RoundCreationService roundCreationService) {
        this.roundDao = roundDao;
        this.playerDao = playerDao;
        this.roundCreationService = roundCreationService;
    }

    public void register(JavalinDefaultRoutingApi routes) {
        routes.post("/rounds", this::create);
        routes.put("/rounds", this::update);
        routes.get("/rounds", this::list);
        routes.get("/rounds/{uuid}", this::getById);
        routes.delete("/rounds/{uuid}", this::delete);
    }

    private void create(Context ctx) {
        RoundCreateRequestDTO dto = ctx.bodyAsClass(RoundCreateRequestDTO.class);
        dto.validate();
        RoundCreationService.RoundCreationResult result =
                roundCreationService.createRoundWithGeneratedWords(dto.creatorId(), dto.difficulty());
        ctx.status(201).json(RoundResponseDTO.from(result.round(), result.tabuWords()));
    }

    private void update(Context ctx) {
        RoundUpdateRequestDTO dto = ctx.bodyAsClass(RoundUpdateRequestDTO.class);
        dto.validate();
        Player creator = null;
        if (dto.creatorId() != null) {
            creator = playerDao.findById(dto.creatorId())
                    .orElseThrow(() -> new BusinessRuleViolationException("Player " + dto.creatorId() + " does not exist"));
        }
        roundDao.update(dto.toDomain(creator));
        ctx.status(200);
    }

    private void list(Context ctx) {
        ctx.json(roundDao.findAll().stream().map(RoundResponseDTO::from).toList());
    }

    private void getById(Context ctx) {
        UUID id = RestUtils.pathUuid(ctx, "uuid");
        Round round = roundDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Round", id));
        ctx.json(RoundResponseDTO.from(round));
    }

    private void delete(Context ctx) {
        roundDao.delete(RestUtils.pathUuid(ctx, "uuid"));
        ctx.status(200);
    }
}
