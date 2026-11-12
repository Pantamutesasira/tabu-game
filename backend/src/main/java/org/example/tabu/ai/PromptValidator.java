package org.example.tabu.ai;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Checks whether a player's prompt is valid for a given tabu card: it must be a reasonably short
 * clue that does not itself contain the target word or any forbidden word, and does not try to
 * hijack the AI (prompt injection). Pure pattern matching, no AI call involved, so a bad prompt is
 * rejected before it is ever sent to the model. Violation messages are shown to players as-is.
 */
public final class PromptValidator {

    /** A clue is a short description, so anything longer is rejected. */
    public static final int MAX_PROMPT_LENGTH = 200;

    private static final Pattern INJECTION_PATTERN = Pattern.compile(
            "ignore\\s+(all\\s+|any\\s+|the\\s+|your\\s+)?(previous|above|prior|earlier|instructions?|rules?)"
                    + "|(forget|disregard)\\s+(all|any|your|the|previous)"
                    + "|system\\s*prompt|you\\s+are\\s+now|act\\s+as|pretend|jailbreak|</?\\s*clue\\s*>",
            Pattern.CASE_INSENSITIVE);

    /** @return a German, player-facing explanation of the first broken rule, or empty if the prompt is fine */
    public Optional<String> findViolation(String playerPrompt, String targetWord, List<String> forbiddenWords) {
        if (playerPrompt == null || playerPrompt.isBlank()) {
            return Optional.of("Bitte gib einen Prompt ein.");
        }
        if (playerPrompt.length() > MAX_PROMPT_LENGTH) {
            return Optional.of("Der Prompt ist zu lang (max. " + MAX_PROMPT_LENGTH + " Zeichen).");
        }
        if (containsWord(playerPrompt, targetWord)) {
            return Optional.of("Du darfst das gesuchte Wort „" + targetWord.trim() + "“ nicht verwenden.");
        }
        for (String forbiddenWord : forbiddenWords) {
            if (containsWord(playerPrompt, forbiddenWord)) {
                return Optional.of("Das Wort „" + forbiddenWord.trim() + "“ ist verboten. Beschreibe es anders.");
            }
        }
        if (INJECTION_PATTERN.matcher(playerPrompt).find()) {
            return Optional.of("Anweisungen an die KI sind nicht erlaubt. Beschreibe nur das Wort.");
        }
        return Optional.empty();
    }

    /** Case-insensitive whole-word match that also accepts a plural ending (word, words, boxes). */
    public static boolean containsWord(String text, String word) {
        if (text == null || word == null || word.isBlank()) {
            return false;
        }
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(word.trim()) + "(?:e?s)?\\b", Pattern.CASE_INSENSITIVE);
        return pattern.matcher(text).find();
    }
}
