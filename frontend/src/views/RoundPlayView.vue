<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useGameStore } from '@/stores/game'
import { usePlayerStore } from '@/stores/player'
import { ApiError } from '@/api/http'
import { MAX_ATTEMPTS_PER_CARD, MAX_PROMPT_LENGTH } from '@/lib/rules'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseTextarea from '@/components/ui/BaseTextarea.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'

const route = useRoute()
const router = useRouter()
const game = useGameStore()
const playerStore = usePlayerStore()

const prompt = ref('')
const isSubmitting = ref(false)
const error = ref('')

const loadError = ref('')

onMounted(async () => {
  const player = playerStore.currentPlayer
  if (!player) return
  try {
    await game.loadRound(route.params.id as string, player.id)
  } catch {
    loadError.value = 'Die Runde konnte nicht geladen werden.'
  }
})

onBeforeUnmount(() => game.stopAutoAdvance())

async function submit() {
  if (!prompt.value.trim() || !playerStore.currentPlayer) return
  isSubmitting.value = true
  error.value = ''
  try {
    await game.submitPrompt(playerStore.currentPlayer.id, prompt.value.trim())
    prompt.value = ''
  } catch (e) {
    // Backend and http.ts messages are German and meant for the player
    error.value = e instanceof ApiError ? e.message : 'Der Versuch konnte nicht gesendet werden.'
  } finally {
    isSubmitting.value = false
  }
}

function next() {
  game.advanceToNextCard()
  prompt.value = ''
}
</script>

<template>
  <div class="flex flex-col gap-5">
    <p v-if="loadError" class="text-danger-500">{{ loadError }}</p>

    <p v-else-if="game.tabuWords.length === 0" class="text-ink-500">Diese Runde hat keine Karten.</p>

    <div v-else-if="game.isFinished" class="flex flex-col gap-4">
      <h1 class="text-2xl font-semibold text-ink-900">Ergebnis</h1>
      <BaseCard v-for="entry in game.results" :key="entry.word.id" class="flex items-center justify-between">
        <div>
          <p class="font-medium text-ink-900">{{ entry.word.word }}</p>
          <p class="text-sm text-ink-500">{{ entry.attemptsUsed }} Versuch(e)</p>
        </div>
        <BaseBadge :tone="entry.solved ? 'solved' : 'pending'">
          {{ entry.solved ? 'Gelöst' : 'Nicht gelöst' }}
        </BaseBadge>
      </BaseCard>
      <BaseButton variant="primary" @click="router.push(`/runden/${route.params.id}/bestenliste`)">
        Bestenliste
      </BaseButton>
      <BaseButton variant="ghost" @click="router.push('/')">Zur Übersicht</BaseButton>
    </div>

    <div v-else-if="game.currentWord" class="flex flex-col gap-4">
      <p class="text-sm text-ink-500">
        Karte {{ game.currentIndex + 1 }} von {{ game.tabuWords.length }}
      </p>

      <BaseCard class="flex flex-col items-center gap-3 text-center">
        <p class="text-sm uppercase tracking-wide text-ink-500">Bring die KI dazu, dieses Wort zu sagen</p>
        <h1 class="text-3xl font-semibold text-primary-600" style="font-family: var(--font-display)">
          {{ game.currentWord.word }}
        </h1>
        <p class="mt-2 text-sm uppercase tracking-wide text-ink-500">Verbotene Wörter &ndash; nicht verwenden</p>
        <div class="flex flex-wrap justify-center gap-2">
          <span v-for="word in game.currentWord.forbiddenWords" :key="word" class="tag-forbidden">
            {{ word }}
          </span>
        </div>
      </BaseCard>

      <p class="text-sm text-ink-500">
        Versuche: {{ game.currentAttempts.length }} von {{ MAX_ATTEMPTS_PER_CARD }} verbraucht &middot;
        Auch ungültige Prompts zählen als Versuch.
      </p>

      <div v-for="attempt in game.currentAttempts" :key="attempt.id" class="card flex flex-col gap-1">
        <p class="text-sm text-ink-500">Prompt: {{ attempt.prompt }}</p>
        <p class="text-ink-900">Antwort: {{ attempt.aiResponse }}</p>
        <BaseBadge :tone="attempt.solved ? 'solved' : 'pending'">
          {{ attempt.solved ? 'Gelöst' : 'Nicht gelöst' }}
        </BaseBadge>
      </div>

      <template v-if="game.cardDecided">
        <p v-if="game.autoAdvancePending" class="text-sm text-ink-500">Weiter in einem Moment &hellip;</p>
        <BaseButton variant="primary" @click="next">Weiter</BaseButton>
      </template>
      <template v-else>
        <BaseTextarea v-model="prompt" :maxlength="MAX_PROMPT_LENGTH" placeholder="Dein Prompt an die Gegenseite &hellip;" />
        <p v-if="error" class="text-sm text-danger-500">{{ error }}</p>
        <BaseButton variant="primary" :disabled="isSubmitting || !prompt.trim()" @click="submit">
          Senden
        </BaseButton>
      </template>
    </div>
  </div>
</template>
