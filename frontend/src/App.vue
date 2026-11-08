<script setup lang="ts"></script>

<template>
  <div class="min-h-screen bg-surface pb-[env(safe-area-inset-bottom)]">
    <header class="sticky top-0 z-10 border-b border-ink-200/60 bg-surface/90 backdrop-blur">
      <div class="mx-auto flex max-w-screen-sm items-center gap-2 px-4 py-3 sm:max-w-screen-md">
        <span class="text-xl font-semibold text-primary-600" style="font-family: var(--font-display)">
          Tabu-Spiel
        </span>
      </div>
    </header>

    <main class="mx-auto max-w-screen-sm px-4 py-5 sm:max-w-screen-md">
      <RouterView />
    </main>
  </div>
</template>
