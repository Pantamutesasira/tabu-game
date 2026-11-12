import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { createRound, listRounds, updateRound } from '@/api/rounds'
import type { Difficulty, Round, RoundWithWords } from '@/api/types'

export const useRoundsStore = defineStore('rounds', () => {
  const rounds = ref<Round[]>([])

  const activeRounds = computed(() => rounds.value.filter((r) => r.active))

  async function fetchRounds(): Promise<void> {
    rounds.value = await listRounds()
  }

  /** The round list view refetches on mount, so the new round is not added to the store here. */
  function startRound(creatorId: string, difficulty: Difficulty): Promise<RoundWithWords> {
    return createRound(creatorId, difficulty)
  }

  /** `updateRound` only forwards the fields the backend accepts, so passing a RoundWithWords is fine. */
  async function activateRound(round: Round): Promise<void> {
    await updateRound({ ...round, active: true })
  }

  return { rounds, activeRounds, fetchRounds, startRound, activateRound }
})
