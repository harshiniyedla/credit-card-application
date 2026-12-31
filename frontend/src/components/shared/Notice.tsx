import { CircleCheck, Info, TriangleAlert } from 'lucide-react'
import type { ReactNode } from 'react'
import { cn } from '@/lib/utils'

const STYLES = {
  error: { box: 'bg-[#fde9ec] text-danger', Icon: TriangleAlert, role: 'alert' },
  success: { box: 'bg-[#e2f5eb] text-[#0b6b43]', Icon: CircleCheck, role: 'status' },
  info: { box: 'bg-mist text-ink', Icon: Info, role: undefined },
}

/** A coloured message box. Errors are read out at once by screen readers. */
export function Notice({ kind = 'info', children, className }: { kind?: keyof typeof STYLES; children: ReactNode; className?: string }) {
  const { box, Icon, role } = STYLES[kind]
  return (
    <div role={role} className={cn('flex gap-3 rounded-xl px-4 py-3.5 text-[15px] font-medium', box, className)}>
      <Icon className={cn('mt-0.5 size-5 shrink-0', kind === 'info' && 'text-royal')} aria-hidden />
      <div className="min-w-0">{children}</div>
    </div>
  )
}
