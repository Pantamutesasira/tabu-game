export type Difficulty = 'EASY' | 'MIDDLE' | 'HARD'

export interface Player {
  id: string
  name: string
}

export interface Round {
  id: string
  createdAt: string
  creatorId: string
  difficulty: Difficulty
  active: boolean
}

export interface TabuWord {
  id: string
  word: string
  forbiddenWords: string[]
  roundIndex: number
  roundId: string
}

export interface RoundWithWords extends Round {
  tabuWords: TabuWord[]
}

export interface SolutionAttempt {
  id: string
  solved: boolean
  submittedAt: string
  prompt: string
  aiResponse: string
  playerId: string
  tabuWordId: string
}
