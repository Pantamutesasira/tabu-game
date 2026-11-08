package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.PlayerDao;
import org.example.tabu.dao.RoundDao;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.rest.dto.RoundCreateRequestDTO;
import org.example.tabu.rest.dto.RoundUpdateRequestDTO;
import org.example.tabu.rest.exception.ValidationException;
import org.example.tabu.rest.mapper.RoundMapper;
import org.example.tabu.rest.service.RoundCreationService;

import java.util.UUID;

public class RoundHandler {

    private final RoundDao roundDao;
    private final PlayerDao playerDao;
    private final RoundCreationService roundCreationService;

    public RoundHandler(RoundDao roundDao, PlayerDao playerDao, RoundCreationService roundCreationService) {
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
                roundCreationService.createRoundWithGeneratedWords(dto.creatorIdAsUuid(), dto.difficultyAsEnum());
        ctx.status(201).json(RoundMapper.toResponseDTOWithWords(result.round(), result.tabuWords()));
    }

    private void update(Context ctx) {
        RoundUpdateRequestDTO dto = ctx.bodyAsClass(RoundUpdateRequestDTO.class);
        dto.validate();
        Player creator = null;
        if (dto.creatorIdAsUuid() != null) {
            creator = playerDao.findById(dto.creatorIdAsUuid())
                    .orElseThrow(() -> new ValidationException("Player " + dto.getCreatorId() + " does not exist"));
        }
        roundDao.update(RoundMapper.toDomain(dto, creator));
        ctx.status(200);
    }

    private void list(Context ctx) {
        ctx.json(roundDao.findAll().stream().map(RoundMapper::toResponseDTO).toList());
    }

    private void getById(Context ctx) {
        UUID id = RestUtils.pathUuid(ctx, "uuid");
        Round round = roundDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Round", id));
        ctx.json(RoundMapper.toResponseDTO(round));
    }

    private void delete(Context ctx) {
        roundDao.delete(RestUtils.pathUuid(ctx, "uuid"));
        ctx.status(200);
    }
}
