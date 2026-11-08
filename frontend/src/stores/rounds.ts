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

  async function startRound(creatorId: string, difficulty: Difficulty): Promise<RoundWithWords> {
    const created = await createRound(creatorId, difficulty)
    rounds.value.push(created)
    return created
  }

  async function activateRound(round: Round): Promise<void> {
    const updated: Round = { ...round, active: true }
    await updateRound(updated)
    const index = rounds.value.findIndex((r) => r.id === round.id)
    if (index !== -1) rounds.value[index] = updated
  }

  return { rounds, activeRounds, fetchRounds, startRound, activateRound }
})
