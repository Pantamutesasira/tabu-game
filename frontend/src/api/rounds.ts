import { get, post, put } from './http'
import type { Difficulty, Round, RoundWithWords } from './types'

export function listRounds(): Promise<Round[]> {
  return get<Round[]>('/rounds')
}

export function getRound(id: string): Promise<Round> {
  return get<Round>(`/rounds/${id}`)
}

export function createRound(creatorId: string, difficulty: Difficulty): Promise<RoundWithWords> {
  return post<RoundWithWords>('/rounds', { creatorId, difficulty })
}

export function updateRound(round: Round): Promise<void> {
  // PUT /rounds rejects unknown fields, so never forward tabuWords from a RoundWithWords
  const { id, createdAt, creatorId, difficulty, active } = round
  return put('/rounds', { id, createdAt, creatorId, difficulty, active })
}
