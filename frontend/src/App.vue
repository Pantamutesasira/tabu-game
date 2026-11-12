<script setup lang="ts">
import { onMounted } from 'vue'
import { usePlayerStore } from '@/stores/player'
import PlayerNamePrompt from '@/components/PlayerNamePrompt.vue'

const playerStore = usePlayerStore()

onMounted(() => {
  playerStore.resolveFromStorage()
})
</script>

<template>
  <div class="min-h-screen bg-surface pb-[env(safe-area-inset-bottom)]">
    <header class="sticky top-0 z-10 border-b border-ink-200/60 bg-surface/90 backdrop-blur">
      <div class="mx-auto flex max-w-screen-sm items-center gap-2 px-4 py-3 sm:max-w-screen-md">
        <span class="text-xl font-semibold text-primary-600" style="font-family: var(--font-display)">
          Tabu-Spiel
        </span>
        <nav class="ml-auto flex gap-4 text-sm font-medium text-ink-600">
          <RouterLink to="/">Runden</RouterLink>
        </nav>
      </div>
    </header>

    <main class="mx-auto max-w-screen-sm px-4 py-5 sm:max-w-screen-md">
      <template v-if="playerStore.isReady">
        <PlayerNamePrompt v-if="!playerStore.currentPlayer" />
        <RouterView v-else />
      </template>
    </main>
  </div>
</template>
