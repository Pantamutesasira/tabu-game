<script setup lang="ts">
import { ref } from 'vue'
import { usePlayerStore } from '@/stores/player'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseInput from '@/components/ui/BaseInput.vue'

const playerStore = usePlayerStore()
const name = ref('')
const isSubmitting = ref(false)
const error = ref('')

async function submit() {
  if (!name.value.trim()) return
  isSubmitting.value = true
  error.value = ''
  try {
    await playerStore.registerName(name.value.trim())
  } catch {
    error.value = 'Das hat leider nicht geklappt. Versuch es noch einmal.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <div class="flex min-h-[70vh] flex-col items-center justify-center">
    <section class="card w-full max-w-sm flex flex-col gap-4 text-center">
      <h1 class="text-2xl font-semibold text-ink-900">Wie heißt du?</h1>
      <p class="text-ink-600">Dein Name wird bei Runden und Versuchen angezeigt.</p>
      <form class="flex flex-col gap-3" @submit.prevent="submit">
        <BaseInput v-model="name" placeholder="Dein Name" />
        <p v-if="error" class="text-sm text-danger-500">{{ error }}</p>
        <BaseButton type="submit" variant="primary" :disabled="isSubmitting || !name.trim()">
          Los geht's
        </BaseButton>
      </form>
    </section>
  </div>
</template>
