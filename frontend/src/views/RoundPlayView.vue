<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useGameStore } from '@/stores/game'
import { usePlayerStore } from '@/stores/player'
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

onMounted(() => {
  game.loadRound(route.params.id as string)
})

async function submit() {
  if (!prompt.value.trim() || !playerStore.currentPlayer) return
  isSubmitting.value = true
  error.value = ''
  try {
    await game.submitPrompt(playerStore.currentPlayer.id, prompt.value.trim())
    prompt.value = ''
  } catch {
    error.value = 'Der Versuch konnte nicht gesendet werden.'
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
    <div v-if="game.isFinished" class="flex flex-col gap-4">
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
      <BaseButton variant="primary" @click="router.push('/')">Zur Übersicht</BaseButton>
    </div>

    <div v-else-if="game.currentWord" class="flex flex-col gap-4">
      <p class="text-sm text-ink-500">
        Karte {{ game.currentIndex + 1 }} von {{ game.tabuWords.length }}
      </p>

      <BaseCard class="flex flex-col items-center gap-3 text-center">
        <p class="text-sm uppercase tracking-wide text-ink-500">Gesuchtes Wort</p>
        <h1 class="text-3xl font-semibold text-primary-600" style="font-family: var(--font-display)">
          {{ game.currentWord.word }}
        </h1>
        <div class="flex flex-wrap justify-center gap-2">
          <span v-for="word in game.currentWord.forbiddenWords" :key="word" class="tag-forbidden">
            {{ word }}
          </span>
        </div>
      </BaseCard>

      <p class="text-sm text-ink-500">Versuch {{ game.currentAttempts.length }} von 4</p>

      <div v-for="attempt in game.currentAttempts" :key="attempt.id" class="card flex flex-col gap-1">
        <p class="text-sm text-ink-500">Prompt: {{ attempt.prompt }}</p>
        <p class="text-ink-900">Antwort: {{ attempt.aiResponse }}</p>
        <BaseBadge :tone="attempt.solved ? 'solved' : 'pending'">
          {{ attempt.solved ? 'Gelöst' : 'Nicht gelöst' }}
        </BaseBadge>
      </div>

      <template v-if="game.cardDecided">
        <BaseButton variant="primary" @click="next">Nächste Karte</BaseButton>
      </template>
      <template v-else>
        <BaseTextarea v-model="prompt" placeholder="Dein Prompt an die Gegenseite &hellip;" />
        <p v-if="error" class="text-sm text-danger-500">{{ error }}</p>
        <BaseButton variant="primary" :disabled="isSubmitting || !prompt.trim()" @click="submit">
          Senden
        </BaseButton>
      </template>
    </div>
  </div>
</template>
