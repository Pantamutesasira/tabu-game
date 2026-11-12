package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.Dao;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.rest.dto.PlayerRequestDTO;
import org.example.tabu.rest.dto.PlayerResponseDTO;

import java.util.UUID;

public class PlayerHandler {

    private final Dao<Player> playerDao;

    public PlayerHandler(Dao<Player> playerDao) {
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
        Player created = playerDao.create(dto.toDomain());
        ctx.status(201).json(PlayerResponseDTO.from(created));
    }

    private void update(Context ctx) {
        PlayerRequestDTO dto = ctx.bodyAsClass(PlayerRequestDTO.class);
        dto.validateForUpdate();
        playerDao.update(new Player(dto.id(), dto.name()));
        ctx.status(200);
    }

    private void list(Context ctx) {
        ctx.json(playerDao.findAll().stream().map(PlayerResponseDTO::from).toList());
    }

    private void getById(Context ctx) {
        UUID id = RestUtils.pathUuid(ctx, "uuid");
        Player player = playerDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Player", id));
        ctx.json(PlayerResponseDTO.from(player));
    }

    private void delete(Context ctx) {
        playerDao.delete(RestUtils.pathUuid(ctx, "uuid"));
        ctx.status(200);
    }
}
