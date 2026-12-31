import { BankCard } from '@/components/shared/BankCard'
import { cn } from '@/lib/utils'
import type { CardType } from '@/types/api'

const LAYERS: { type: CardType; height: number }[] = [
  { type: 'VISA', height: -30 },
  { type: 'GOLD', height: 80 },
  { type: 'PLATINUM', height: 190 },
]

/** The three cards floating above each other. The selected one slides out. */
export function CardStack({ selected, className }: { selected?: CardType; className?: string }) {
  return (
    <div role="img" aria-label="Platinum, Gold and Visa cards floating in a stack" className={cn('relative h-150', className)}>
      <div className="absolute top-[57%] left-1/2 -mt-[114px] -ml-[180px] w-[360px] transform-3d [transform:rotateX(54deg)_rotateZ(-42deg)]">
        <div className="absolute inset-0 rounded-[30px] bg-navy opacity-25 blur-[26px] [transform:translateZ(-90px)]" />
        {LAYERS.map(({ type, height }, i) => (
          <div
            key={type}
            className={cn('transition-transform duration-700 ease-[cubic-bezier(.2,.9,.2,1)] transform-3d', i > 0 && 'absolute inset-0')}
            style={{ transform: layerPosition(type, height, type === selected) }}
          >
            <div className="animate-[float_5s_ease-in-out_infinite]" style={{ animationDelay: `${i * -1.3}s` }}>
              <BankCard type={type} expiry="12/31" />
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

function layerPosition(type: CardType, height: number, isSelected: boolean) {
  if (!isSelected) return `translate3d(0, 0, ${height}px)`
  return type === 'PLATINUM' ? `translate3d(0, 0, ${height + 20}px)` : `translate3d(-64px, 0, ${height}px)`
}
