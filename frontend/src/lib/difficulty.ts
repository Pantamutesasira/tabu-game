import type { Difficulty } from '@/api/types'

export const DIFFICULTY_LABELS: Record<Difficulty, string> = {
  EASY: 'Leicht',
  MIDDLE: 'Mittel',
  HARD: 'Schwer',
}

export const DIFFICULTY_BADGE_TONE: Record<Difficulty, 'easy' | 'middle' | 'hard'> = {
  EASY: 'easy',
  MIDDLE: 'middle',
  HARD: 'hard',
}
