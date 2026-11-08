package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.dao.RoundDao;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.TabuWordRequestDTO;
import org.example.tabu.rest.exception.ValidationException;
import org.example.tabu.rest.mapper.TabuWordMapper;

import java.util.List;
import java.util.UUID;

public class TabuWordHandler {

    private final TabuWordDao tabuWordDao;
    private final RoundDao roundDao;

    public TabuWordHandler(TabuWordDao tabuWordDao, RoundDao roundDao) {
        this.tabuWordDao = tabuWordDao;
        this.roundDao = roundDao;
    }

    public void register(JavalinDefaultRoutingApi routes) {
        routes.post("/tabuwords", this::create);
        routes.put("/tabuwords", this::update);
        routes.get("/tabuwords", this::list);
        routes.get("/tabuwords/{uuid}", this::getById);
        routes.delete("/tabuwords/{uuid}", this::delete);
    }

    private void create(Context ctx) {
        TabuWordRequestDTO dto = ctx.bodyAsClass(TabuWordRequestDTO.class);
        dto.validateForCreate();
        Round round = resolveRound(dto.roundIdAsUuid());
        TabuWord created = tabuWordDao.create(TabuWordMapper.toDomain(dto, round));
        ctx.status(201).json(TabuWordMapper.toResponseDTO(created));
    }

    private void update(Context ctx) {
        TabuWordRequestDTO dto = ctx.bodyAsClass(TabuWordRequestDTO.class);
        dto.validateForUpdate();
        Round round = resolveRound(dto.roundIdAsUuid());
        tabuWordDao.update(TabuWordMapper.toDomain(dto, round));
        ctx.status(200);
    }

    private void list(Context ctx) {
        UUID roundId = RestUtils.queryUuid(ctx, "round");
        Integer index = RestUtils.queryInt(ctx, "index");

        List<TabuWord> words = roundId != null ? tabuWordDao.findByRoundId(roundId) : tabuWordDao.findAll();
        if (index != null) {
            words = words.stream().filter(w -> w.roundIndex() == index).toList();
        }
        ctx.json(words.stream().map(TabuWordMapper::toResponseDTO).toList());
    }

    private void getById(Context ctx) {
        UUID id = RestUtils.pathUuid(ctx, "uuid");
        TabuWord tabuWord = tabuWordDao.findById(id).orElseThrow(() -> new EntityNotFoundException("TabuWord", id));
        ctx.json(TabuWordMapper.toResponseDTO(tabuWord));
    }

    private void delete(Context ctx) {
        tabuWordDao.delete(RestUtils.pathUuid(ctx, "uuid"));
        ctx.status(200);
    }

    private Round resolveRound(UUID roundId) {
        return roundDao.findById(roundId)
                .orElseThrow(() -> new ValidationException("Round " + roundId + " does not exist"));
    }
}
