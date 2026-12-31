import type { CardType } from '@/types/api'

export interface ScorePreview { score: number; card: CardType | null; limit: number | null; reason: string }

/** Which card each score gives. The same table as in the backend. */
const RESULTS: Record<number, { card: CardType; limit: number }> = {
  500: { card: 'PLATINUM', limit: 40_000 },
  300: { card: 'GOLD', limit: 20_000 },
  150: { card: 'VISA', limit: 10_000 },
}

/** Only a preview while typing. The real score and decision always come from the server. */
export function previewScore(salary: number, cardsHeld: number): ScorePreview {
  if (cardsHeld >= 2) return resultFor(300, 'You already hold two or more credit cards')
  if (salary > 200_000) return resultFor(500, 'Your annual salary is above $200,000')
  if (salary >= 50_000) return resultFor(150, 'Your annual salary is between $50,000 and $200,000')
  return resultFor(50, 'Your annual salary is below $50,000')
}

export function resultFor(score: number, reason: string): ScorePreview {
  const result = RESULTS[score]
  return { score, reason, card: result?.card ?? null, limit: result?.limit ?? null }
}
