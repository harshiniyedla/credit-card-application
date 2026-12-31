import { BriefcaseBusiness, Check, FileText, ShieldCheck, UserRound, type LucideIcon } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { submitApplication } from '@/api/applications'
import { toProblem } from '@/api/problem'
import { EmptyState, Page } from '@/components/layout/Page'
import { useAccount } from '@/context/AccountContext'
import { IdentityStep } from '@/features/application/IdentityStep'
import { PersonalStep } from '@/features/application/PersonalStep'
import { ResultPreview } from '@/features/application/ResultPreview'
import { ReviewStep } from '@/features/application/ReviewStep'
import { WorkStep } from '@/features/application/WorkStep'
import { cn } from '@/lib/utils'
import type { IdentityInput, IdentityValues, PersonalInput, PersonalValues, WorkInput, WorkValues } from '@/schemas/application'

const STEPS: [LucideIcon, string][] = [
  [UserRound, 'Personal details'], [BriefcaseBusiness, 'Employment'], [ShieldCheck, 'Identity'], [FileText, 'Review and submit'],
]
/** Which step a field is on, to open the right step when the server refuses a value. */
const STEP_OF_FIELD: Record<string, number> = {
  fullName: 0, phone: 0, dateOfBirth: 0, address: 0,
  employmentType: 1, employerName: 1, annualSalary: 1, existingCardCount: 1,
  documentType: 2, documentNumber: 2,
}

/** The four-step form. Answers live in memory only, so nothing private is stored in the browser. */
export function ApplyPage() {
  const { application, profile, reload } = useAccount()
  const navigate = useNavigate()
  const [step, setStep] = useState(0)
  const [personal, setPersonal] = useState<PersonalInput>({
    fullName: profile?.fullName ?? '', phone: profile?.phone ?? '', dateOfBirth: profile?.dateOfBirth ?? '', address: profile?.address ?? '',
  })
  const [work, setWork] = useState<WorkInput>({ employmentType: 'SALARIED', employerName: '', annualSalary: '', existingCardCount: 0 })
  const [identity, setIdentity] = useState<IdentityInput>({ documentType: 'PASSPORT', documentNumber: '' })
  // The checked and cleaned values, ready to send
  const [ready, setReady] = useState<{ personal?: PersonalValues; work?: WorkValues; identity?: IdentityValues }>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string>>({})
  const [problem, setProblem] = useState<string | null>(null)

  if (application && application.status !== 'DOCUMENTS_REQUIRED') {
    return (
      <Page title="Apply for a card" intro="You can have one open application at a time">
        <EmptyState title="You have already applied" text={`Application ${application.referenceNo} is on its way or approved, so you do not need another one.`} action={{ name: 'Go to my dashboard', to: '/dashboard' }} />
      </Page>
    )
  }

  async function submit() {
    if (!ready.personal || !ready.work || !ready.identity) return
    setProblem(null)
    try {
      await submitApplication({ ...ready.personal, ...ready.work, ...ready.identity })
      await reload()
      navigate('/dashboard')
    } catch (error) {
      const answer = toProblem(error)
      // The phone number is the only value that can clash with another customer.
      const fields = answer.code === 'PHONE_ALREADY_USED' ? { phone: answer.message } : answer.fieldErrors
      const steps = Object.keys(fields).map((field) => STEP_OF_FIELD[field]).filter((number) => number !== undefined)
      setServerErrors(fields)
      setProblem(answer.message)
      if (steps.length > 0) setStep(Math.min(...steps))
    }
  }

  function next<T>(key: keyof typeof ready, value: T) {
    setReady((old) => ({ ...old, [key]: value }))
    setServerErrors({})
    setProblem(null)
    setStep((old) => old + 1)
  }

  const back = () => setStep((old) => old - 1)

  return (
    <Page title="Apply for a card" intro="Your answers are kept as you move between steps">
      <ol className="grid grid-cols-4 gap-2 sm:gap-4.5">
        {STEPS.map(([Icon, name], i) => {
          const StepIcon = i < step ? Check : Icon
          return (
            <li key={name} aria-current={i === step ? 'step' : undefined} className={cn('flex flex-col gap-2.5', i === step ? 'font-bold' : 'font-medium', i > step && 'text-muted')}>
              <span className={cn('h-1.5 rounded-full transition-colors duration-500', i < step ? 'bg-good' : i === step ? 'bg-brand' : 'bg-line')} />
              <span className="flex items-center gap-2"><StepIcon className="size-4.5 shrink-0" aria-hidden /><span className="max-md:sr-only">{name}</span></span>
            </li>
          )
        })}
      </ol>
      <div className="grid items-start gap-5.5 xl:grid-cols-[1.25fr_1fr]">
        <section className="panel p-6 sm:p-8">
          {step === 0 && <PersonalStep values={personal} onChange={setPersonal} serverErrors={serverErrors} onNext={(value) => next('personal', value)} />}
          {step === 1 && <WorkStep values={work} onChange={setWork} serverErrors={serverErrors} onNext={(value) => next('work', value)} onBack={back} />}
          {step === 2 && <IdentityStep values={identity} onChange={setIdentity} serverErrors={serverErrors} onNext={(value) => next('identity', value)} onBack={back} />}
          {step === 3 && ready.personal && ready.work && ready.identity && (
            <ReviewStep personal={ready.personal} work={ready.work} identity={ready.identity} problem={problem} onSubmit={submit} onBack={back} onEdit={setStep} />
          )}
        </section>
        <ResultPreview name={personal.fullName} salary={work.annualSalary} cardsHeld={work.existingCardCount} />
      </div>
    </Page>
  )
}
