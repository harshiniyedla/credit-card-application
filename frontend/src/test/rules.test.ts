import { describe, expect, it } from 'vitest'
import { formatCardNumber, formatExpiry, formatSalary } from '@/lib/format'
import { isHardToGuess } from '@/lib/pinRules'
import { previewScore } from '@/lib/scorePreview'
import { latestBirthday } from '@/schemas/application'

describe('score preview follows the table in the problem statement', () => {
  it.each([
    [240_000, 2, 300, 'GOLD', 20_000],
    [10_000, 2, 300, 'GOLD', 20_000],
    [200_001, 1, 500, 'PLATINUM', 40_000],
    [200_000, 0, 150, 'VISA', 10_000],
    [50_000, 0, 150, 'VISA', 10_000],
    [49_999, 0, 50, null, null],
  ])('salary %i with %i cards gives %i', (salary, cards, score, card, limit) => {
    expect(previewScore(salary, cards)).toMatchObject({ score, card, limit })
  })
})

it.each([['1111', false], ['1234', false], ['9876', false], ['123', false], ['2580', true], ['1123', true]])('PIN %s is allowed: %s', (pin, allowed) => {
  expect(isHardToGuess(pin)).toBe(allowed)
})

it('formats what people type', () => {
  expect(formatSalary('0240000')).toBe('240,000')
  expect(formatSalary('1234.567')).toBe('1,234.56')
  expect(formatCardNumber('99991234123412349')).toBe('9999 1234 1234 1234')
  expect(formatExpiry('2031-12-31')).toBe('12/31')
})

it('allows someone who turns 18 today', () => {
  expect(latestBirthday(new Date(2026, 11, 31))).toBe('2008-12-31')
})
