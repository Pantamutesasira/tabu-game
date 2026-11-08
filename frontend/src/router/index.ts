import { createRouter, createWebHistory } from 'vue-router'
import RoundsListView from '@/views/RoundsListView.vue'
import RoundCreateView from '@/views/RoundCreateView.vue'
import RoundPlayView from '@/views/RoundPlayView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'rounds-list', component: RoundsListView },
    { path: '/runden/neu', name: 'round-create', component: RoundCreateView },
    { path: '/runden/:id/spielen', name: 'round-play', component: RoundPlayView },
  ],
})

export default router
