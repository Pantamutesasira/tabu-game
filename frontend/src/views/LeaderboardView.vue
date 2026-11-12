<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { listPlayers } from '@/api/players'
import { getRound } from '@/api/rounds'
import { listAttempts } from '@/api/solutionAttempts'
import { listTabuWords } from '@/api/tabuWords'
import type { Round } from '@/api/types'
import { usePlayerStore } from '@/stores/player'
import { buildLeaderboard, type LeaderboardEntry } from '@/lib/leaderboard'
import { DIFFICULTY_BADGE_TONE, DIFFICULTY_LABELS } from '@/lib/difficulty'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const route = useRoute()
const playerStore = usePlayerStore()
const roundId = route.params.id as string

const round = ref<Round | null>(null)
const totalCards = ref(0)
const entries = ref<LeaderboardEntry[]>([])
const isLoading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const [loadedRound, words, attempts, players] = await Promise.all([
      getRound(roundId),
      listTabuWords({ roundId }),
      listAttempts({ roundId }),
      listPlayers(),
    ])
    round.value = loadedRound
    totalCards.value = words.length
    entries.value = buildLeaderboard(players, attempts, words.length)
  } catch {
    error.value = 'Die Bestenliste konnte nicht geladen werden.'
  } finally {
    isLoading.value = false
  }
})
</script>

<template>
  <div class="flex flex-col gap-5">
    <div class="flex items-center justify-between gap-3">
      <h1 class="text-2xl font-semibold text-ink-900">Bestenliste</h1>
      <BaseBadge v-if="round" :tone="DIFFICULTY_BADGE_TONE[round.difficulty]">
        {{ DIFFICULTY_LABELS[round.difficulty] }}
      </BaseBadge>
    </div>

    <p v-if="isLoading" class="text-ink-500">Lade Bestenliste &hellip;</p>
    <p v-else-if="error" class="text-danger-500">{{ error }}</p>
    <p v-else-if="entries.length === 0" class="text-ink-500">
      In dieser Runde wurde noch nichts gespielt.
    </p>

    <div v-else class="flex flex-col gap-3">
      <BaseCard
        v-for="(entry, index) in entries"
        :key="entry.player.id"
        class="flex items-center justify-between"
      >
        <div class="flex items-center gap-3">
          <span class="w-6 text-lg font-semibold text-primary-600">{{ index + 1 }}</span>
          <div>
            <p class="font-medium text-ink-900">
              {{ entry.player.name }}
              <span v-if="entry.player.id === playerStore.currentPlayer?.id" class="text-sm text-ink-500">
                (du)
              </span>
            </p>
            <p class="text-sm text-ink-500">
              {{ entry.solvedCards }} von {{ totalCards }} gelöst
              <template v-if="!entry.finished">&middot; noch nicht fertig</template>
            </p>
          </div>
        </div>
        <p class="font-semibold text-ink-900">{{ entry.attempts }} Versuch(e)</p>
      </BaseCard>
    </div>

    <RouterLink to="/" class="text-sm font-medium text-primary-600">&larr; Zur Übersicht</RouterLink>
  </div>
</template>
