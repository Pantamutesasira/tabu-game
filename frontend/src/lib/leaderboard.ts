import type { Player, SolutionAttempt } from '@/api/types'
import { MAX_ATTEMPTS_PER_CARD } from '@/lib/rules'

export interface LeaderboardEntry {
  player: Player
  solvedCards: number
  attempts: number
  /** True once every card of the round is decided (solved or all attempts used). */
  finished: boolean
}

/**
 * Ranks the players of ONE round (pass only that round's attempts). Players who finished the round
 * come first, ordered by the attempts they needed (fewer is better). Players still in progress
 * follow, ordered by cards solved, then attempts. Ties fall back to the name. Players without any
 * attempt are left out.
 */
export function buildLeaderboard(
  players: Player[],
  attempts: SolutionAttempt[],
  totalCards: number,
): LeaderboardEntry[] {
  const byPlayer = new Map<string, Map<string, { count: number; solved: boolean }>>()
  for (const attempt of attempts) {
    const cards = byPlayer.get(attempt.playerId) ?? new Map()
    const card = cards.get(attempt.tabuWordId) ?? { count: 0, solved: false }
    card.count += 1
    card.solved ||= attempt.solved
    cards.set(attempt.tabuWordId, card)
    byPlayer.set(attempt.playerId, cards)
  }

  return players
    .filter((player) => byPlayer.has(player.id))
    .map((player) => {
      const cards = [...byPlayer.get(player.id)!.values()]
      const decided = cards.filter((c) => c.solved || c.count >= MAX_ATTEMPTS_PER_CARD).length
      return {
        player,
        solvedCards: cards.filter((c) => c.solved).length,
        attempts: cards.reduce((sum, c) => sum + c.count, 0),
        finished: totalCards > 0 && decided >= totalCards,
      }
    })
    .sort((a, b) => {
      if (a.finished !== b.finished) return a.finished ? -1 : 1
      const byProgress =
        a.finished
          ? a.attempts - b.attempts || b.solvedCards - a.solvedCards
          : b.solvedCards - a.solvedCards || a.attempts - b.attempts
      return byProgress || a.player.name.localeCompare(b.player.name)
    })
}
