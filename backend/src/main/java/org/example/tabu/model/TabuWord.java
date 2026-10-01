package org.example.tabu.model;

import java.util.List;
import java.util.UUID;

public record TabuWord(UUID id, String word, List<String> forbiddenWords, int roundIndex, Round round) {
}
