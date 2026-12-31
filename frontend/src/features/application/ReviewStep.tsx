import { ArrowRight } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Facts } from '@/components/layout/Page'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { DOCUMENT_NAMES, EMPLOYMENT_NAMES, formatDate, formatMoney } from '@/lib/format'
import type { IdentityValues, PersonalValues, WorkValues } from '@/schemas/application'

interface Props {
  personal: PersonalValues
  work: WorkValues
  identity: IdentityValues
  problem: string | null
  onSubmit: () => Promise<void>
  onBack: () => void
  onEdit: (step: number) => void
}

export function ReviewStep({ personal, work, identity, problem, onSubmit, onBack, onEdit }: Props) {
  const [sending, setSending] = useState(false)

  async function send() {
    setSending(true)
    await onSubmit().finally(() => setSending(false))
  }

  return (
    <div className="flex flex-col gap-6">
      <div>
        <h2 className="text-2xl tracking-tight">Check your answers</h2>
        <p className="mt-1 text-muted">You cannot change them after you submit.</p>
      </div>
      <Group title="Personal details" onEdit={() => onEdit(0)}>
        <Facts rows={[['Full name', personal.fullName], ['Phone number', personal.phone], ['Date of birth', formatDate(personal.dateOfBirth)], ['Address', personal.address]]} />
      </Group>
      <Group title="Employment" onEdit={() => onEdit(1)}>
        <Facts rows={[
          ['Employment type', EMPLOYMENT_NAMES[work.employmentType]],
          ...(work.employerName && work.employmentType !== 'RETIRED' ? [['Employer or business', work.employerName] as [string, ReactNode]] : []),
          ['Annual salary', formatMoney(work.annualSalary)],
          ['Credit cards held', work.existingCardCount],
        ]} />
      </Group>
      <Group title="Identity" onEdit={() => onEdit(2)}>
        <Facts rows={[['Document type', DOCUMENT_NAMES[identity.documentType]], ['Document ID', identity.documentNumber]]} />
      </Group>
      {problem && <Notice kind="error">{problem}</Notice>}
      <div className="flex flex-wrap-reverse justify-between gap-3 border-t border-[#d8e2ee] pt-5.5">
        <Button variant="outline" onClick={onBack} disabled={sending}>Back</Button>
        <Button onClick={send} busy={sending}>Submit application {!sending && <ArrowRight aria-hidden />}</Button>
      </div>
    </div>
  )
}

function Group({ title, onEdit, children }: { title: string; onEdit: () => void; children: ReactNode }) {
  return (
    <section>
      <div className="flex items-center justify-between">
        <h3 className="text-lg">{title}</h3>
        <button type="button" onClick={onEdit} aria-label={`Edit ${title.toLowerCase()}`} className="min-h-11 rounded-lg px-3 font-semibold text-royal hover:bg-mist">Edit</button>
      </div>
      {children}
    </section>
  )
}
