import { defineStore } from 'pinia'
import { ref } from 'vue'
import { createPlayer, getPlayer } from '@/api/players'
import type { Player } from '@/api/types'

const STORAGE_KEY = 'tabu-player-id'

export const usePlayerStore = defineStore('player', () => {
  const currentPlayer = ref<Player | null>(null)
  const isReady = ref(false)

  async function resolveFromStorage(): Promise<void> {
    const storedId = localStorage.getItem(STORAGE_KEY)
    if (storedId) {
      try {
        currentPlayer.value = await getPlayer(storedId)
      } catch {
        localStorage.removeItem(STORAGE_KEY)
        currentPlayer.value = null
      }
    }
    isReady.value = true
  }

  async function registerName(name: string): Promise<void> {
    const player = await createPlayer(name)
    localStorage.setItem(STORAGE_KEY, player.id)
    currentPlayer.value = player
  }

  return { currentPlayer, isReady, resolveFromStorage, registerName }
})
