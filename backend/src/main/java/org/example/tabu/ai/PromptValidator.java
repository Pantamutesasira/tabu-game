package org.example.tabu.ai;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Checks whether a player's prompt is valid for a given tabu card, i.e. it does not
 * itself contain the target word or any of the forbidden words. Pure word-boundary
 * matching, no AI call involved, so it can reject an obviously-cheating prompt before
 * it is ever sent to the model.
 */
public final class PromptValidator {

    public boolean isValid(String playerPrompt, String targetWord, List<String> forbiddenWords) {
        if (playerPrompt == null || playerPrompt.isBlank()) {
            return false;
        }
        if (containsWord(playerPrompt, targetWord)) {
            return false;
        }
        for (String forbiddenWord : forbiddenWords) {
            if (containsWord(playerPrompt, forbiddenWord)) {
                return false;
            }
        }
        return true;
    }

    private boolean containsWord(String text, String word) {
        if (word == null || word.isBlank()) {
            return false;
        }
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(word.trim()) + "\\b", Pattern.CASE_INSENSITIVE);
        return pattern.matcher(text).find();
    }
}
