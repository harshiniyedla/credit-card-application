import { cn } from '@/lib/utils'

/** The orange crown and the name. "dark" is for use on a dark background. */
export function Logo({ dark = false, className }: { dark?: boolean; className?: string }) {
  return (
    <span className={cn('flex items-center gap-3 font-display text-xl font-bold whitespace-nowrap', dark ? 'text-white' : 'text-ink', className)}>
      <svg viewBox="0 0 36 36" className="size-9 shrink-0" aria-hidden>
        <path d="M4 11l7 6 7-11 7 11 7-6-3 17H7z" className="fill-brand" />
        <path d="M7 31.5h22" stroke={dark ? '#fff' : '#0a2a4a'} strokeWidth="2.5" strokeLinecap="round" />
      </svg>
      Royal Finance
    </span>
  )
}
