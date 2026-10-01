# Tabu-KI

Multiplayer Taboo game where players write prompts to get an LLM to say a target word
without using any of its forbidden words. School IT project (ITP 12, Schuljahr 2025/2026).

## Running locally

```
docker compose up
```

This starts:
- **MariaDB** (port `3306`), initialized from `backend/src/main/resources/schema.sql`.
- **Ollama** (port `11434`), which auto-pulls the default model (`llama3.2:3b`) on first start.

Backend connection settings live in `backend/src/main/resources/db.properties` (database) and
`backend/src/main/resources/ai.properties` (AI model).

## AI model choice

### Comparison

We ran `backend/src/test/java/org/example/tabu/ai/ModelBenchmark.java` (a small manual tool, not
part of the test suite) three times per candidate on CPU-only hardware, calling both
`sendPlayerPrompt` and `generateTabuTasks` for EASY and HARD difficulty each time. Raw output is
kept in `backend/src/test/ModelBenchMark.txt`.

| Model           | Avg. chat latency | Avg. card-gen latency | Card generation quality |
|-----------------|--------------------|------------------------|--------------------------|
| `llama3.2:1b`   | ~5.9s              | ~3.4s                  | Unreliable — only 1 of 6 calls returned valid JSON, the rest got cut off mid-array. |
| `llama3.2:3b`   | ~10.5s             | ~7.0s                  | Rock solid — 6 of 6 calls returned exactly the requested cards, correctly spaced multi-word answers (e.g. "Reign of Terror"), no duplicate forbidden words. |
| `qwen2.5:1.5b`  | ~1.7s              | ~1.4s                  | Fast but unusable as-is — ignored the requested card count (always returned 1 instead of 3) and on HARD difficulty sometimes reused the target word itself as a "forbidden" word. |
| `gemma2:2b`     | ~6.7s              | ~6.0s                  | Mostly good — always returned the right count, but occasionally duplicated a forbidden word within a card and squashed multi-word targets together (`WorldWarII`, `FrenchRevolution`). |

### Chosen model

**`llama3.2:3b`.** It was the only candidate that got card generation right every single time in
our tests :
   - correct count, exactly 5 distinct forbidden words, properly formatted multi-word targets. 
   - `qwen2.5:1.5b` and `gemma2:2b` are noticeably faster, but both produced cards with real defects (wrong counts, duplicate or self-referential forbidden words) that we'd rather not ship to players
   - `llama3.2:1b` simply isn't reliable enough — it failed to produce valid JSON in 5 of 6 attempts. 
   - Since card generation only happens once per round (not once per prompt), the extra few seconds of `llama3.2:3b` felt like a fair trade for not having to add retry/repair logic around broken AI output.

### Configuration

Defaults, in `backend/src/main/resources/ai.properties`:

| Setting       | Value  | Why |
|---------------|--------|-----|
| `temperature` | `0.7`  | Enough randomness to vary card topics/wording across rounds, without the model frequently drifting into incoherent or malformed JSON. |
| `top-p`       | `0.9`  | Keeps sampling to the most plausible tokens while still allowing some lexical variety. |
| `top-k`       | `40`   | A conventional middle-ground cutoff that limits the sampling pool without collapsing to greedy/deterministic output. |

Adjust these once you've run the benchmark, if a different balance works better for the chosen
model.

## Card variety strategy

`OllamaTabuAI.generateTabuTasks` picks a random topic category per difficulty (see
`TOPIC_CATEGORIES` in `OllamaTabuAI`, e.g. EASY → everyday objects/animals/food/colors) and folds
it into the generation prompt, so repeated calls for the same difficulty don't converge on the
same handful of words. Returned cards are also de-duplicated by target word within a single
response.

## Prompt validity strategy

`PromptValidator` checks a player's prompt against the target word and its 5 forbidden words
using case-insensitive, word-boundary-aware matching (so `"category"` doesn't falsely match the
forbidden word `"cat"`), rejecting a prompt that already gives away or includes a banned term
before it's ever sent to the model.
