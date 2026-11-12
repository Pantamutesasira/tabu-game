# Tabu-KI

Multiplayer Taboo game where players write prompts to get an LLM to say a target word
without using any of its forbidden words. School IT project (ITP 12, Schuljahr 2026/2027).

## Running locally

### Backend stack (database, AI, REST API)

```
docker compose up --build
```

This starts:
- **MariaDB** (port `3306`), initialized from `backend/src/main/resources/schema.sql`.
- **Ollama** (port `11434`), which auto-pulls the default model (`llama3.2:3b`) on first start.
- **Backend** (port `8080`), the Javalin REST API. All endpoints live under
  `http://localhost:8080/test/resources`, e.g. `GET http://localhost:8080/test/resources/players`.

Rebuild with `--build` after backend changes. The image bakes in `backend/docker/db.properties` and
`backend/docker/ai.properties`, which point at the compose service names instead of `localhost`.

Connection settings for running the backend outside Docker live in
`backend/src/main/resources/db.properties` (database) and `backend/src/main/resources/ai.properties`
(AI model).

### Frontend

```
cd frontend
npm install
npm run dev
```

Vue 3 + Vite + Pinia + Tailwind. It talks to the backend only through the REST API; the base URL
comes from `VITE_API_BASE_URL` (see `frontend/.env.example`, default
`http://localhost:8080/test/resources`).

### Tests

```
cd backend
mvn test                          # unit and integration tests (needs Docker for Testcontainers/MariaDB)
mvn clean install site -P test    # same, plus the JaCoCo HTML report in target/site/jacoco and the 80% branch gate
```

Tests tagged `ai-integration` need a live Ollama and are excluded by default. Run them with:

```
mvn test -Dtests.excludedGroups=none -Dgroups=ai-integration
```

CI (`.github/workflows/ci.yml`) runs the default suite with a 2 minute timeout.

## REST API

Base path: `/test/resources`. Bodies are JSON; an invalid body returns `400` with `{"error": "..."}`.

| Resource | Methods |
|----------|---------|
| `/players` | `POST` (201/400), `PUT` (200/400/404), `GET`, `GET /{uuid}` (200/404), `DELETE /{uuid}` (200/404) |
| `/rounds` | same as players. `POST` generates the cards with the AI and returns the round with its `tabuWords`; `GET`/`PUT` responses exclude them |
| `/tabuwords` | same as players; `GET ?round={uuid}&index={n}` filters |
| `/solutionattempts` | `POST` (201/400) and `GET ?player={uuid}&round={uuid}` only |

## Game rules as implemented

- A player has at most **4 attempts per card**. A card is finished when it is solved or the
  attempts are used up, then the next card appears automatically.
- A prompt that breaks the rules (contains the target or a forbidden word, too long, looks like an
  instruction to the AI) is **not sent to the AI but still counts as an attempt**, as in the
  "Weiterer Versuch" branch of the Sprint 1a flow chart. The rule hint is stored as the attempt's
  `aiResponse`. If the AI itself fails, nothing is stored and no attempt is used.
- The **leaderboard is per round**: players who finished every card are ranked by the attempts they
  needed (fewer is better), followed by players still playing.

## AI model choice

### Comparison

Ran `backend/src/test/java/org/example/tabu/ai/ModelBenchmark.java` (a small manual tool, not
part of the test suite) three times per candidate on CPU-only hardware, calling both
`sendPlayerPrompt` and `generateTabuTasks` for EASY and HARD difficulty each time. Raw output is
kept in `backend/benchmark/ModelBenchMark.txt`.

| Model           | Avg. chat latency | Avg. card-gen latency | Card generation quality |
|-----------------|--------------------|------------------------|--------------------------|
| `llama3.2:1b`   | ~5.9s              | ~3.4s                  | Unreliable — only 1 of 6 calls returned valid JSON, the rest got cut off mid-array. |
| `llama3.2:3b`   | ~10.5s             | ~7.0s                  | Reliable in our runs — 6 of 6 calls returned exactly the requested cards, correctly spaced multi-word answers (e.g. "Reign of Terror"), no duplicate forbidden words. |
| `qwen2.5:1.5b`  | ~1.7s              | ~1.4s                  | Fast but unusable as-is — ignored the requested card count (always returned 1 instead of 3) and on HARD difficulty sometimes reused the target word itself as a "forbidden" word. |
| `gemma2:2b`     | ~6.7s              | ~6.0s                  | Mostly good — always returned the right count, but occasionally duplicated a forbidden word within a card and squashed multi-word targets together (`WorldWarII`, `FrenchRevolution`). |

### Chosen model

**`llama3.2:3b`.** It was the only candidate that got card generation right every single time in
our tests:
   - correct count, exactly 5 distinct forbidden words, properly formatted multi-word targets.
   - `qwen2.5:1.5b` and `gemma2:2b` are noticeably faster, but both produced cards with real defects (wrong counts, duplicate or self-referential forbidden words) that we'd rather not ship to players.
   - `llama3.2:1b` simply isn't reliable enough — it failed to produce valid JSON in 5 of 6 attempts.
   - Card generation only happens once per round (not once per prompt), so the extra few seconds of `llama3.2:3b` are a fair trade. Even this model can slip occasionally, which is why generation also validates every card and re-asks (see below).

### Configuration

Defaults, in `backend/src/main/resources/ai.properties`:

| Setting       | Value  | Why |
|---------------|--------|-----|
| `temperature` | `0.7`  | Enough randomness to vary card topics/wording across rounds, without the model frequently drifting into incoherent or malformed JSON. |
| `top-p`       | `0.9`  | Keeps sampling to the most plausible tokens while still allowing some lexical variety. |
| `top-k`       | `40`   | A conventional middle-ground cutoff that limits the sampling pool without collapsing to greedy/deterministic output. |

Prompts: player prompts are sent with a **system prompt** that confines the model to the guesser role
(it answers with one word, or `???` for anything that is not a description) and the clue is wrapped
in `<clue>` tags so it is treated as data, not instructions. Card generation uses a separate user
prompt that asks for a JSON array only.

## Card variety and validity strategy

`OllamaTabuAI.generateTabuTasks`:

- **Variety:** it picks a random topic category per difficulty (from `TOPIC_CATEGORIES`, e.g.
  EASY → everyday objects/animals/food/colors) and folds it into the prompt, so repeated calls for
  the same difficulty don't converge on the same handful of words. Cards are de-duplicated by
  target word.
- **Validity:** every card must have a non-blank word and exactly 5 distinct, non-blank forbidden
  words, none of which contains the target word. Invalid cards are dropped instead of failing the
  whole round.
- **Retry:** if fewer valid cards than requested come back, the model is asked up to two more times
  for just the missing ones (and told which targets to avoid). If at least one valid card exists
  the round is created with those; if none do, creating the round fails with an AI error.

## Prompt validity strategy

`PromptValidator` checks a player's prompt against the target word and its 5 forbidden words using
case-insensitive, word-boundary-aware matching that also accepts a plural ending (so `"category"`
doesn't falsely match `"cat"`, but `"cats"` does). It also rejects empty or over-long prompts
(max. 200 characters) and prompts that look like instructions to the AI ("ignore previous
instructions", "system prompt", …). A violation comes back as a German hint for the player and is
never sent to the model; see "Game rules as implemented" for how it counts.
