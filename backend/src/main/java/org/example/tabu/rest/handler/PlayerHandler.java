package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.PlayerDao;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.rest.dto.PlayerRequestDTO;
import org.example.tabu.rest.mapper.PlayerMapper;

import java.util.UUID;

public class PlayerHandler {

    private final PlayerDao playerDao;

    public PlayerHandler(PlayerDao playerDao) {
        this.playerDao = playerDao;
    }

    public void register(JavalinDefaultRoutingApi routes) {
        routes.post("/players", this::create);
        routes.put("/players", this::update);
        routes.get("/players", this::list);
        routes.get("/players/{uuid}", this::getById);
        routes.delete("/players/{uuid}", this::delete);
    }

    private void create(Context ctx) {
        PlayerRequestDTO dto = ctx.bodyAsClass(PlayerRequestDTO.class);
        dto.validateForCreate();
        Player created = playerDao.create(PlayerMapper.toDomain(dto));
        ctx.status(201).json(PlayerMapper.toResponseDTO(created));
    }

    private void update(Context ctx) {
        PlayerRequestDTO dto = ctx.bodyAsClass(PlayerRequestDTO.class);
        dto.validateForUpdate();
        playerDao.update(new Player(dto.idAsUuid(), dto.getName()));
        ctx.status(200);
    }

    private void list(Context ctx) {
        ctx.json(playerDao.findAll().stream().map(PlayerMapper::toResponseDTO).toList());
    }

    private void getById(Context ctx) {
        UUID id = RestUtils.pathUuid(ctx, "uuid");
        Player player = playerDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Player", id));
        ctx.json(PlayerMapper.toResponseDTO(player));
    }

    private void delete(Context ctx) {
        playerDao.delete(RestUtils.pathUuid(ctx, "uuid"));
        ctx.status(200);
    }
}
