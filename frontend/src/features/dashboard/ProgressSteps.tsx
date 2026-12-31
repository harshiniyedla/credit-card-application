import { motion } from 'framer-motion'
import { Check, FileText, LoaderCircle, LockKeyhole } from 'lucide-react'
import { Panel } from '@/components/layout/Page'
import { formatTime } from '@/lib/format'
import { cn } from '@/lib/utils'
import type { Application, Card } from '@/types/api'

interface Step { name: string; note: string; done: boolean }

/** How far the application has come. */
export function ProgressSteps({ application, card }: { application: Application; card: Card | null }) {
  const steps = stepsFor(application, card)
  const doneCount = steps.filter((step) => step.done).length
  const share = Math.min(doneCount, steps.length - 1) / (steps.length - 1)

  return (
    <Panel>
      <div className="mb-6.5 flex flex-wrap items-center justify-between gap-2.5">
        <h2 className="text-lg">Application progress</h2>
        <span className="text-muted">{doneCount} of {steps.length} steps done</span>
      </div>
      <ol className="relative flex flex-col gap-4 sm:flex-row sm:gap-1.5">
        <li aria-hidden className="absolute top-5.5 hidden h-1 bg-[#cbd8e8] sm:block" style={{ left: `${50 / steps.length}%`, right: `${50 / steps.length}%` }}>
          <motion.div className="h-1 origin-left bg-good" initial={{ scaleX: 0 }} animate={{ scaleX: share }} transition={{ duration: 0.9 }} />
        </li>
        {steps.map((step, i) => (
          <li key={step.name} aria-current={i === doneCount ? 'step' : undefined} className="relative flex flex-1 items-center gap-3 sm:flex-col sm:text-center">
            <StepIcon step={step} current={i === doneCount} />
            <div className="leading-snug">
              <p className="font-semibold">{step.name}</p>
              <p className="text-sm text-muted">{step.note}</p>
            </div>
          </li>
        ))}
      </ol>
    </Panel>
  )
}

function StepIcon({ step, current }: { step: Step; current: boolean }) {
  const Icon = step.done ? Check : step.name === 'Set PIN' ? LockKeyhole : step.name === 'Documents' ? FileText : LoaderCircle
  return (
    <span className={cn('box-content grid size-10 shrink-0 place-items-center rounded-full border-4 border-white',
      step.done ? 'bg-good text-white' : current ? 'animate-[pulse-ring_2s_infinite] bg-brand text-ink' : 'bg-[#cbd8e8] text-muted')}>
      <Icon className={cn('size-4.5', Icon === LoaderCircle && current && 'animate-spin')} strokeWidth={2.6} aria-hidden />
    </span>
  )
}

function stepsFor(application: Application, card: Card | null): Step[] {
  const decided = application.decidedAt ? formatTime(application.decidedAt) : null
  const start: Step[] = [
    { name: 'Submitted', note: formatTime(application.submittedAt), done: true },
    { name: 'Scored', note: decided ?? 'Working on it', done: decided !== null },
  ]
  if (application.status === 'DOCUMENTS_REQUIRED') return [...start, { name: 'Documents', note: 'Needed next', done: false }]
  return [
    ...start,
    { name: 'Approved', note: decided ?? 'Not yet', done: application.status === 'APPROVED' },
    { name: 'Card created', note: card ? 'Done' : 'Not yet', done: card !== null },
    { name: 'Set PIN', note: card?.status === 'ACTIVE' ? 'Done' : card ? 'Your turn' : 'Not yet', done: card?.status === 'ACTIVE' },
  ]
}
