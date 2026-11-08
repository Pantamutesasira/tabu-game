<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    tone?: 'easy' | 'middle' | 'hard' | 'solved' | 'pending' | 'neutral'
  }>(),
  {
    tone: 'neutral',
  },
)

const toneClasses: Record<string, string> = {
  easy: 'bg-accent-100 text-accent-700',
  middle: 'bg-warn-100 text-warn-600',
  hard: 'bg-danger-100 text-danger-600',
  solved: 'bg-accent-500 text-white',
  pending: 'bg-ink-100 text-ink-600',
  neutral: 'bg-ink-100 text-ink-700',
}

const classes = computed(() => toneClasses[props.tone])
</script>

<template>
  <span class="badge" :class="classes">
    <slot />
  </span>
</template>
