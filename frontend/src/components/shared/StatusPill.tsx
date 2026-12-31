import { CircleCheck, Clock, FileText } from 'lucide-react'
import { STATUS_NAMES } from '@/lib/format'
import { cn } from '@/lib/utils'
import type { ApplicationStatus } from '@/types/api'

const STYLES = {
  SUBMITTED: { color: 'bg-[#e6eefc] text-royal', Icon: Clock },
  APPROVED: { color: 'bg-[#e2f5eb] text-[#0b6b43]', Icon: CircleCheck },
  DOCUMENTS_REQUIRED: { color: 'bg-[#ffefe4] text-[#93400f]', Icon: FileText },
}

export function StatusPill({ status }: { status: ApplicationStatus }) {
  const { color, Icon } = STYLES[status]
  return (
    <span className={cn('inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1 text-sm font-semibold whitespace-nowrap', color)}>
      <Icon className="size-4" aria-hidden />
      {STATUS_NAMES[status]}
    </span>
  )
}
