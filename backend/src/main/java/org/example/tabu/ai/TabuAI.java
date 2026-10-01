package org.example.tabu.ai;

import org.example.tabu.model.Round;

import java.util.List;

public interface TabuAI {

    /**
     * KI führt den übergebenen Spieler-Prompt aus
     * und gibt dessen Antwort auf diesen Prompt zurück
     * @param playerPrompt
     * @return
     */
    String sendPlayerPrompt(String playerPrompt);

    /**
     * Generiert anhand der Parameter eine entsprechende Liste
     * an Tabu-Aufgaben
     * @param number
     * @param difficulty
     * @return
     */
    List<TabuTaskDTO> generateTabuTasks(int number, Round.Difficulty difficulty);
}
