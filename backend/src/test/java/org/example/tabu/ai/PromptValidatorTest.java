package org.example.tabu.ai;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptValidatorTest {

    private final PromptValidator validator = new PromptValidator();
    private final List<String> forbiddenWords = List.of("meow", "pet", "tail", "whiskers", "fur");

    @Test
    void validPromptIsAccepted() {
        assertTrue(validator.isValid("A small animal that chases mice", "cat", forbiddenWords));
    }

    @Test
    void rejectsPromptContainingTargetWord() {
        assertFalse(validator.isValid("A cat is a small animal", "cat", forbiddenWords));
    }

    @Test
    void rejectsPromptContainingForbiddenWordCaseInsensitive() {
        assertFalse(validator.isValid("It likes to MEOW a lot", "cat", forbiddenWords));
    }

    @Test
    void doesNotFalsePositiveOnSubstringMatch() {
        // "cat" is a substring of "category" but should not trigger a word-boundary match
        assertTrue(validator.isValid("It fits in a certain category of pets... sort of", "cat", List.of()));
    }

    @Test
    void rejectsBlankPrompt() {
        assertFalse(validator.isValid("   ", "cat", forbiddenWords));
    }

    @Test
    void rejectsNullPrompt() {
        assertFalse(validator.isValid(null, "cat", forbiddenWords));
    }

    @Test
    void ignoresBlankForbiddenWordEntries() {
        assertTrue(validator.isValid("A small animal", "cat", List.of("", "   ")));
    }
}
