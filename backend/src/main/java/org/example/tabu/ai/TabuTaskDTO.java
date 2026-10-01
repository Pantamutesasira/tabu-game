package org.example.tabu.ai;

import java.util.List;

public record TabuTaskDTO(String word, List<String> forbiddenWords) {
}
