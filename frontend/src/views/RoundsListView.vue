<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoundsStore } from '@/stores/rounds'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import { DIFFICULTY_BADGE_TONE, DIFFICULTY_LABELS } from '@/lib/difficulty'

const roundsStore = useRoundsStore()
const isLoading = ref(true)

onMounted(async () => {
  await roundsStore.fetchRounds()
  isLoading.value = false
})
</script>

<template>
  <div class="flex flex-col gap-5">
    <div class="flex items-center justify-between gap-3">
      <h1 class="text-2xl font-semibold text-ink-900">Aktive Runden</h1>
      <RouterLink to="/runden/neu">
        <BaseButton variant="primary">Neue Runde</BaseButton>
      </RouterLink>
    </div>

    <p v-if="isLoading" class="text-ink-500">Lade Runden &hellip;</p>
    <p v-else-if="roundsStore.activeRounds.length === 0" class="text-ink-500">
      Noch keine aktive Runde. Erstelle eine neue, um loszulegen.
    </p>

    <div v-else class="flex flex-col gap-3 sm:grid sm:grid-cols-2">
      <BaseCard v-for="round in roundsStore.activeRounds" :key="round.id" class="flex flex-col gap-3">
        <BaseBadge :tone="DIFFICULTY_BADGE_TONE[round.difficulty]">
          {{ DIFFICULTY_LABELS[round.difficulty] }}
        </BaseBadge>
        <RouterLink :to="`/runden/${round.id}/spielen`">
          <BaseButton variant="secondary" class="w-full">Spielen</BaseButton>
        </RouterLink>
        <RouterLink :to="`/runden/${round.id}/bestenliste`">
          <BaseButton variant="ghost" class="w-full">Bestenliste</BaseButton>
        </RouterLink>
      </BaseCard>
    </div>
  </div>
</template>
