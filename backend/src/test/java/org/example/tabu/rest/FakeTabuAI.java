package org.example.tabu.rest;

import org.example.tabu.ai.TabuAI;
import org.example.tabu.ai.TabuTaskDTO;
import org.example.tabu.exception.AiException;
import org.example.tabu.model.Round;

import java.util.ArrayList;
import java.util.List;

/**
 * Configurable fake {@link TabuAI} used by REST-assured integration tests so they never
 * talk to a real Ollama instance. Canned outputs can be set per instance, and an
 * {@link AiException} can be requested on demand for failure-path tests.
 */
public class FakeTabuAI implements TabuAI {

    private List<TabuTaskDTO> tasksToReturn = defaultTasks();
    private String responseToReturn = "I don't know";
    private boolean throwOnGenerate = false;
    private boolean throwOnSendPrompt = false;

    private static List<TabuTaskDTO> defaultTasks() {
        List<TabuTaskDTO> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            tasks.add(new TabuTaskDTO("Word" + i, List.of("f1", "f2", "f3", "f4", "f5")));
        }
        return tasks;
    }

    public void setTasksToReturn(List<TabuTaskDTO> tasksToReturn) {
        this.tasksToReturn = tasksToReturn;
    }

    public void setResponseToReturn(String responseToReturn) {
        this.responseToReturn = responseToReturn;
    }

    public void setThrowOnGenerate(boolean throwOnGenerate) {
        this.throwOnGenerate = throwOnGenerate;
    }

    public void setThrowOnSendPrompt(boolean throwOnSendPrompt) {
        this.throwOnSendPrompt = throwOnSendPrompt;
    }

    @Override
    public String sendPlayerPrompt(String playerPrompt) {
        if (throwOnSendPrompt) {
            throw new AiException("Fake AI configured to fail");
        }
        return responseToReturn;
    }

    @Override
    public List<TabuTaskDTO> generateTabuTasks(int number, Round.Difficulty difficulty) {
        if (throwOnGenerate) {
            throw new AiException("Fake AI configured to fail");
        }
        return tasksToReturn;
    }
}
