import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { listTabuWords } from '@/api/tabuWords'
import { submitAttempt } from '@/api/solutionAttempts'
import type { SolutionAttempt, TabuWord } from '@/api/types'

const MAX_ATTEMPTS_PER_CARD = 4

export const useGameStore = defineStore('game', () => {
  const tabuWords = ref<TabuWord[]>([])
  const currentIndex = ref(0)
  const attemptsByWordId = ref<Record<string, SolutionAttempt[]>>({})
  const lastResult = ref<SolutionAttempt | null>(null)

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

  async function loadRound(roundId: string): Promise<void> {
    tabuWords.value = (await listTabuWords({ roundId })).sort((a, b) => a.roundIndex - b.roundIndex)
    currentIndex.value = 0
    attemptsByWordId.value = {}
    lastResult.value = null
  }

  async function submitPrompt(playerId: string, prompt: string): Promise<void> {
    const word = currentWord.value
    if (!word) return

    const attempt = await submitAttempt(playerId, word.id, prompt)
    const existing = attemptsByWordId.value[word.id] ?? []
    attemptsByWordId.value = { ...attemptsByWordId.value, [word.id]: [...existing, attempt] }
    lastResult.value = attempt
  }

  function advanceToNextCard(): void {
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
    results,
    loadRound,
    submitPrompt,
    advanceToNextCard,
  }
})
