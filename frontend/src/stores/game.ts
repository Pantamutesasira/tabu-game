import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { listTabuWords } from '@/api/tabuWords'
import { listAttempts, submitAttempt } from '@/api/solutionAttempts'
import type { SolutionAttempt, TabuWord } from '@/api/types'
import { MAX_ATTEMPTS_PER_CARD } from '@/lib/rules'

/** How long the last AI answer stays visible before the next card appears on its own. */
const AUTO_ADVANCE_DELAY_MS = 2500

export const useGameStore = defineStore('game', () => {
  const tabuWords = ref<TabuWord[]>([])
  const currentIndex = ref(0)
  const attemptsByWordId = ref<Record<string, SolutionAttempt[]>>({})
  const lastResult = ref<SolutionAttempt | null>(null)
  const autoAdvancePending = ref(false)
  let autoAdvanceTimer: ReturnType<typeof setTimeout> | null = null

  const currentWord = computed<TabuWord | null>(() => tabuWords.value[currentIndex.value] ?? null)
  const isFinished = computed(() => currentIndex.value >= tabuWords.value.length)

  const currentAttempts = computed(() =>
    currentWord.value ? (attemptsByWordId.value[currentWord.value.id] ?? []) : [],
  )

  const cardDecided = computed(
    () =>
      currentAttempts.value.some((a) => a.solved) ||
      currentAttempts.value.length >= MAX_ATTEMPTS_PER_CARD,
  )

  const results = computed(() =>
    tabuWords.value.map((word) => {
      const attempts = attemptsByWordId.value[word.id] ?? []
      return {
        word,
        solved: attempts.some((a) => a.solved),
        attemptsUsed: attempts.length,
      }
    }),
  )

  function stopAutoAdvance(): void {
    if (autoAdvanceTimer) clearTimeout(autoAdvanceTimer)
    autoAdvanceTimer = null
    autoAdvancePending.value = false
  }

  async function loadRound(roundId: string, playerId: string): Promise<void> {
    stopAutoAdvance()
    const [words, attempts] = await Promise.all([
      listTabuWords({ roundId }),
      listAttempts({ playerId, roundId }),
    ])
    tabuWords.value = words.sort((a, b) => a.roundIndex - b.roundIndex)

    // Attempts persist in the backend, so rebuild them to resume where the player left off
    const grouped: Record<string, SolutionAttempt[]> = {}
    for (const attempt of [...attempts].sort((a, b) => a.submittedAt.localeCompare(b.submittedAt))) {
      ;(grouped[attempt.tabuWordId] ??= []).push(attempt)
    }
    attemptsByWordId.value = grouped

    const firstUndecided = tabuWords.value.findIndex((word) => {
      const list = grouped[word.id] ?? []
      return !list.some((a) => a.solved) && list.length < MAX_ATTEMPTS_PER_CARD
    })
    currentIndex.value = firstUndecided === -1 ? tabuWords.value.length : firstUndecided
    lastResult.value = null
  }

  async function submitPrompt(playerId: string, prompt: string): Promise<void> {
    const word = currentWord.value
    if (!word) return

    const attempt = await submitAttempt(playerId, word.id, prompt)
    const existing = attemptsByWordId.value[word.id] ?? []
    attemptsByWordId.value = { ...attemptsByWordId.value, [word.id]: [...existing, attempt] }
    lastResult.value = attempt

    // Solved, or all attempts used: move on automatically after a short pause to read the answer
    if (cardDecided.value) {
      stopAutoAdvance()
      autoAdvancePending.value = true
      autoAdvanceTimer = setTimeout(advanceToNextCard, AUTO_ADVANCE_DELAY_MS)
    }
  }

  function advanceToNextCard(): void {
    stopAutoAdvance()
    currentIndex.value += 1
    lastResult.value = null
  }

  return {
    tabuWords,
    currentIndex,
    currentWord,
    currentAttempts,
    cardDecided,
    isFinished,
    lastResult,
    autoAdvancePending,
    results,
    loadRound,
    submitPrompt,
    advanceToNextCard,
    stopAutoAdvance,
  }
})
