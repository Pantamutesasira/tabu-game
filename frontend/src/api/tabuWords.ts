import { get, post, put, del } from './http'
import type { TabuWord } from './types'

export function listTabuWords(filter?: { roundId?: string; index?: number }): Promise<TabuWord[]> {
  const params = new URLSearchParams()
  if (filter?.roundId) params.set('round', filter.roundId)
  if (filter?.index !== undefined) params.set('index', String(filter.index))
  const query = params.toString()
  return get<TabuWord[]>(`/tabuwords${query ? `?${query}` : ''}`)
}

export function createTabuWord(
  word: string,
  forbiddenWords: string[],
  roundIndex: number,
  roundId: string,
): Promise<TabuWord> {
  return post<TabuWord>('/tabuwords', { word, forbiddenWords, roundIndex, roundId })
}

export function updateTabuWord(tabuWord: TabuWord): Promise<void> {
  return put('/tabuwords', tabuWord)
}

export function deleteTabuWord(id: string): Promise<void> {
  return del(`/tabuwords/${id}`)
}
