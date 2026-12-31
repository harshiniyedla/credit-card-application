import { Check } from 'lucide-react'
import { cn } from '@/lib/utils'

/** Rules that turn green as soon as they are met. */
export function RuleList({ rules }: { rules: { text: string; met: boolean }[] }) {
  return (
    <ul className="flex flex-col gap-2.5">
      {rules.map(({ text, met }) => (
        <li key={text} className="flex items-center gap-2.5">
          <span className={cn('grid size-6 shrink-0 place-items-center rounded-full text-white transition-colors', met ? 'bg-good' : 'bg-[#8fa3b9]')}>
            <Check className="size-3.5" strokeWidth={3.5} aria-hidden />
          </span>
          {text}
          <span className="sr-only">{met ? '(done)' : '(not yet)'}</span>
        </li>
      ))}
    </ul>
  )
}
