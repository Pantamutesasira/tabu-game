import { get, post, put, del } from './http'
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
  return put('/rounds', round)
}

export function deleteRound(id: string): Promise<void> {
  return del(`/rounds/${id}`)
}
