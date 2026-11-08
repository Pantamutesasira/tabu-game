import { get, post } from './http'
import type { SolutionAttempt } from './types'

export function submitAttempt(
  playerId: string,
  tabuWordId: string,
  prompt: string,
): Promise<SolutionAttempt> {
  return post<SolutionAttempt>('/solutionattempts', { playerId, tabuWordId, prompt })
}

export function listAttempts(filter?: {
  playerId?: string
  roundId?: string
}): Promise<SolutionAttempt[]> {
  const params = new URLSearchParams()
  if (filter?.playerId) params.set('player', filter.playerId)
  if (filter?.roundId) params.set('round', filter.roundId)
  const query = params.toString()
  return get<SolutionAttempt[]>(`/solutionattempts${query ? `?${query}` : ''}`)
}
