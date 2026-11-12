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
    cards.value.forEach(remember)
  } catch {
    createError.value = 'Die Runde konnte nicht erstellt werden. Versuch es noch einmal.'
  } finally {
    isCreating.value = false
  }
}

const actionError = ref('')

async function guarded(action: () => Promise<void>, message: string, onError?: () => void) {
  actionError.value = ''
  try {
    await action()
  } catch {
    actionError.value = message
    onError?.()
  }
}

// Last version of each card the backend accepted, so a rejected edit can be rolled back and
// untouched cards don't trigger a pointless PUT on blur.
const savedCards = new Map<string, string>()

function remember(card: TabuWord) {
  savedCards.set(card.id, JSON.stringify(card))
}

function restore(card: TabuWord) {
  const saved = savedCards.get(card.id)
  if (saved) Object.assign(card, JSON.parse(saved))
}

function saveCard(card: TabuWord) {
  // The backend rejects blank words, so tidy up first: blank forbidden words are simply dropped.
  card.word = card.word.trim()
  card.forbiddenWords = card.forbiddenWords.map((w) => w.trim()).filter((w) => w !== '')
  if (JSON.stringify(card) === savedCards.get(card.id)) return

  return guarded(
    async () => {
      if (!card.word || card.forbiddenWords.length === 0) throw new Error('invalid card')
      await updateTabuWord(card)
      remember(card)
    },
    'Die Karte konnte nicht gespeichert werden. Sie braucht ein Wort und mindestens ein verbotenes Wort.',
    () => restore(card),
  )
}

function removeCard(card: TabuWord) {
  return guarded(async () => {
    await deleteTabuWord(card.id)
    savedCards.delete(card.id)
    cards.value = cards.value.filter((c) => c.id !== card.id)
  }, 'Die Karte konnte nicht gelöscht werden.')
}

const draftWord = ref('')
const draftForbidden = ref('')

function addCard() {
  const current = round.value
  if (!current) return
  const word = draftWord.value.trim()
  const forbiddenWords = draftForbidden.value
    .split(',')
    .map((w) => w.trim())
    .filter((w) => w !== '')
  if (!word || forbiddenWords.length === 0) {
    actionError.value = 'Eine neue Karte braucht ein Wort und mindestens ein verbotenes Wort (mit Komma getrennt).'
    return
  }
  return guarded(async () => {
    const nextIndex = cards.value.reduce((max, c) => Math.max(max, c.roundIndex), -1) + 1
    const created = await createTabuWord(word, forbiddenWords, nextIndex, current.id)
    cards.value.push(created)
    remember(created)
    draftWord.value = ''
    draftForbidden.value = ''
  }, 'Die Karte konnte nicht hinzugefügt werden.')
}

function addForbiddenWord(card: TabuWord) {
  // Blank until the player types; it is only saved (and dropped again if still blank) on blur
  card.forbiddenWords.push('')
}

function removeForbiddenWord(card: TabuWord, index: number) {
  card.forbiddenWords.splice(index, 1)
  return saveCard(card)
}

async function activate() {
  if (!round.value || cards.value.length === 0) return
  isActivating.value = true
  actionError.value = ''
  try {
    await roundsStore.activateRound(round.value)
    router.push('/')
  } catch {
    actionError.value = 'Die Runde konnte nicht aktiviert werden.'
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
              class="w-24 bg-transparent focus:outline-none"
              placeholder="Wort"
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

      <BaseCard class="flex flex-col gap-3">
        <p class="text-sm font-medium text-ink-600">Eigene Karte hinzufügen</p>
        <BaseInput v-model="draftWord" placeholder="Gesuchtes Wort" />
        <BaseInput v-model="draftForbidden" placeholder="Verbotene Wörter, mit Komma getrennt" />
        <BaseButton variant="secondary" :disabled="!draftWord.trim()" @click="addCard">
          + Karte hinzufügen
        </BaseButton>
      </BaseCard>

      <p v-if="actionError" class="text-sm text-danger-500">{{ actionError }}</p>
      <p v-if="cards.length === 0" class="text-sm text-ink-500">
        Eine Runde braucht mindestens eine Karte, bevor sie aktiviert werden kann.
      </p>

      <BaseButton variant="primary" :disabled="isActivating || cards.length === 0" @click="activate">
        Runde aktivieren
      </BaseButton>
    </section>
  </div>
</template>
