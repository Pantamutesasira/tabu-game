<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { usePlayerStore } from '@/stores/player'
import { useRoundsStore } from '@/stores/rounds'
import { createTabuWord, deleteTabuWord, updateTabuWord } from '@/api/tabuWords'
import type { Difficulty, RoundWithWords, TabuWord } from '@/api/types'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import { DIFFICULTY_LABELS } from '@/lib/difficulty'

const router = useRouter()
const playerStore = usePlayerStore()
const roundsStore = useRoundsStore()

const difficulties: Difficulty[] = ['EASY', 'MIDDLE', 'HARD']
const isCreating = ref(false)
const createError = ref('')
const round = ref<RoundWithWords | null>(null)
const cards = ref<TabuWord[]>([])
const isActivating = ref(false)

async function pickDifficulty(difficulty: Difficulty) {
  if (!playerStore.currentPlayer) return
  isCreating.value = true
  createError.value = ''
  try {
    const created = await roundsStore.startRound(playerStore.currentPlayer.id, difficulty)
    round.value = created
    cards.value = [...created.tabuWords].sort((a, b) => a.roundIndex - b.roundIndex)
  } catch {
    createError.value = 'Die Runde konnte nicht erstellt werden. Versuch es noch einmal.'
  } finally {
    isCreating.value = false
  }
}

async function saveCard(card: TabuWord) {
  await updateTabuWord(card)
}

async function removeCard(card: TabuWord) {
  await deleteTabuWord(card.id)
  cards.value = cards.value.filter((c) => c.id !== card.id)
}

async function addCard() {
  if (!round.value) return
  const nextIndex = cards.value.length
  const created = await createTabuWord('neues Wort', ['verbotenes Wort'], nextIndex, round.value.id)
  cards.value.push(created)
}

function addForbiddenWord(card: TabuWord) {
  card.forbiddenWords.push('neues Wort')
}

function removeForbiddenWord(card: TabuWord, index: number) {
  card.forbiddenWords.splice(index, 1)
}

async function activate() {
  if (!round.value) return
  isActivating.value = true
  try {
    await roundsStore.activateRound(round.value)
    router.push('/')
  } finally {
    isActivating.value = false
  }
}
</script>

<template>
  <div class="flex flex-col gap-5">
    <h1 class="text-2xl font-semibold text-ink-900">Neue Runde</h1>

    <section v-if="!round" class="flex flex-col gap-4">
      <p class="text-ink-600">Wähle einen Schwierigkeitsgrad &mdash; die Karten werden automatisch erstellt.</p>
      <div class="flex flex-col gap-3">
        <BaseButton
          v-for="difficulty in difficulties"
          :key="difficulty"
          variant="secondary"
          :disabled="isCreating"
          @click="pickDifficulty(difficulty)"
        >
          {{ DIFFICULTY_LABELS[difficulty] }}
        </BaseButton>
      </div>
      <p v-if="createError" class="text-sm text-danger-500">{{ createError }}</p>
      <p v-if="isCreating" class="text-sm text-ink-500">Karten werden erstellt &hellip;</p>
    </section>

    <section v-else class="flex flex-col gap-4">
      <p class="text-sm text-ink-500">Die Karten wurden automatisch erstellt. Du kannst sie anpassen.</p>

      <BaseCard v-for="card in cards" :key="card.id" class="flex flex-col gap-3">
        <BaseInput v-model="card.word" placeholder="Gesuchtes Wort" @blur="saveCard(card)" />

        <div class="flex flex-wrap gap-2">
          <span v-for="(word, index) in card.forbiddenWords" :key="index" class="tag-forbidden gap-1">
            <input
              v-model="card.forbiddenWords[index]"
              class="w-20 bg-transparent focus:outline-none"
              @blur="saveCard(card)"
            />
            <button type="button" aria-label="Wort entfernen" @click="removeForbiddenWord(card, index)">
              &times;
            </button>
          </span>
          <button type="button" class="tag-forbidden" @click="addForbiddenWord(card)">+ Wort</button>
        </div>

        <BaseButton variant="ghost" @click="removeCard(card)">Karte löschen</BaseButton>
      </BaseCard>

      <BaseButton variant="ghost" @click="addCard">+ Karte hinzufügen</BaseButton>

      <BaseButton variant="primary" :disabled="isActivating" @click="activate">
        Runde aktivieren
      </BaseButton>
    </section>
  </div>
</template>
