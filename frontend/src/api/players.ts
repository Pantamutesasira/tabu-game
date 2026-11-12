import { get, post } from './http'
import type { Player } from './types'

export function createPlayer(name: string): Promise<Player> {
  return post<Player>('/players', { name })
}

export function listPlayers(): Promise<Player[]> {
  return get<Player[]>('/players')
}

export function getPlayer(id: string): Promise<Player> {
  return get<Player>(`/players/${id}`)
}
