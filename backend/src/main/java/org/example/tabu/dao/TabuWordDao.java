package org.example.tabu.dao;

import org.example.tabu.model.TabuWord;

import java.util.List;
import java.util.UUID;

public interface TabuWordDao extends Dao<TabuWord> {

    List<TabuWord> findByRoundId(UUID roundId);
}
