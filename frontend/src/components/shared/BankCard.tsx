import { CARD_NAMES } from '@/lib/format'
import { cn } from '@/lib/utils'
import type { CardType } from '@/types/api'

export const CARD_COLORS: Record<CardType, string> = {
  PLATINUM: 'bg-linear-135 from-[#124e84] to-[#05182e] text-white',
  GOLD: 'bg-linear-135 from-[#edb73c] to-[#bc8014] text-[#2b2106]',
  VISA: 'bg-linear-135 from-[#0a88b0] to-[#045573] text-white',
}

interface Props { type: CardType; name?: string; number?: string; expiry?: string; className?: string }

/** The front of a card. It fills the width it is given and keeps the shape of a real card. */
export function BankCard({ type, name = 'Your name', number = '•••• •••• •••• ••••', expiry = '••/••', className }: Props) {
  return (
    <div className={cn('@container relative aspect-[1.586] w-full overflow-hidden rounded-[20px] shadow-[0_26px_50px_rgb(6_24_44/0.38),inset_0_1px_0_rgb(255_255_255/0.35)]', CARD_COLORS[type], className)}>
      <EngravedLines />
      <div className="relative flex h-full flex-col justify-between px-[6.5%] py-[6%]">
        <div className="flex items-center justify-between font-display text-[4.6cqw] font-bold">
          <span>Royal Finance</span>
          <span className="font-medium">{CARD_NAMES[type]}</span>
        </div>
        <div className="flex items-center gap-[3.5cqw]">
          <svg viewBox="0 0 50 38" className="w-[12cqw]" aria-hidden>
            <rect width="50" height="38" rx="7" fill="#ebdcae" />
            <path d="M0 13h16v12H0M50 13H34v12h16M16 0v38M34 0v38" stroke="#9c8340" fill="none" strokeWidth="1.4" />
          </svg>
          <svg viewBox="0 0 24 28" className="w-[6cqw]" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" aria-hidden>
            <path d="M5 9q4 5 0 10M11 6q6 8 0 16M17 3q8 11 0 22" />
          </svg>
        </div>
        <div>
          <div className="text-[5.6cqw] leading-snug font-medium tracking-[0.09em] whitespace-nowrap tabular-nums">{number}</div>
          <div className="mt-[2cqw] flex justify-between gap-4 text-[4cqw] font-medium">
            <span className="truncate">{name}</span>
            <span>{expiry}</span>
          </div>
        </div>
      </div>
    </div>
  )
}

/** Fine curved lines, like the ones printed on banknotes. */
export function EngravedLines({ opacity = 0.17 }: { opacity?: number }) {
  return (
    <svg viewBox="0 0 400 252" preserveAspectRatio="none" className="absolute inset-0 size-full" aria-hidden>
      <path d={LINES} fill="none" stroke="#fff" strokeOpacity={opacity} vectorEffect="non-scaling-stroke" />
    </svg>
  )
}

const LINES = Array.from({ length: 22 }, (_, i) => {
  const down = i * 15.5
  return `M0 ${38 + down}C120 ${189 + down * 0.35} 220 ${-88 + down * 0.9} 400 ${13 + down * 0.55}`
}).join('')
