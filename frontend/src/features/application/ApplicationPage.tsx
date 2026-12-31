import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getApplication } from '@/api/applications'
import { toProblem, type ApiProblem } from '@/api/problem'
import { EmptyState, Facts, Page, Panel } from '@/components/layout/Page'
import { LoadingScreen } from '@/components/shared/LoadingScreen'
import { Notice } from '@/components/shared/Notice'
import { StatusPill } from '@/components/shared/StatusPill'
import { useAccount } from '@/context/AccountContext'
import { ProgressSteps } from '@/features/dashboard/ProgressSteps'
import { ScoreGauge } from '@/features/dashboard/ScoreGauge'
import { CARD_NAMES, DOCUMENT_NAMES, EMPLOYMENT_NAMES, formatMoment, formatMoney } from '@/lib/format'
import type { Application } from '@/types/api'

/** One application: status, score, decision and what was sent. */
export function ApplicationPage() {
  const { id = '' } = useParams()
  const { application: newest, card } = useAccount()
  const [application, setApplication] = useState<Application | null>(null)
  const [problem, setProblem] = useState<ApiProblem | null>(null)

  useEffect(() => {
    getApplication(id).then(setApplication, (error) => setProblem(toProblem(error)))
  }, [id, newest?.status])

  if (problem?.status === 404 || problem?.status === 400) {
    return (
      <Page title="Application" intro="Status, score and decision">
        <EmptyState title="Application not found" text="It does not exist, or it belongs to someone else." action={{ name: 'See my applications', to: '/applications' }} />
      </Page>
    )
  }
  if (problem) return <Notice kind="error">{problem.message}</Notice>
  if (!application) return <LoadingScreen />

  const { creditScore, decisionReason, cardType, creditLimit } = application
  return (
    <Page title={`Application ${application.referenceNo}`} intro={`Submitted: ${formatMoment(application.submittedAt)}`}>
      <ProgressSteps application={application} card={application.status === 'APPROVED' ? card : null} />
      <div className="grid items-start gap-5.5 lg:grid-cols-2">
        <Panel title="Decision">
          {creditScore !== null && decisionReason && <div className="mb-4"><ScoreGauge score={creditScore} reason={decisionReason} /></div>}
          <Facts rows={[
            ['Status', <StatusPill key="status" status={application.status} />],
            ['Card', cardType ? CARD_NAMES[cardType] : 'None yet'],
            ['Credit limit', creditLimit ? formatMoney(creditLimit) : 'Not set yet'],
            ['Decided', application.decidedAt ? formatMoment(application.decidedAt) : 'Not yet'],
          ]} />
        </Panel>
        <Panel title="What you sent us">
          <Facts rows={[
            ['Employment type', EMPLOYMENT_NAMES[application.employmentType]],
            ...(application.employerName ? [['Employer or business', application.employerName] as [string, string]] : []),
            ['Annual salary', formatMoney(application.annualSalary)],
            ['Credit cards held', application.existingCardCount],
            ['Identity document', `${DOCUMENT_NAMES[application.documentType]}, ends in ${application.documentLast4}`],
          ]} />
        </Panel>
      </div>
    </Page>
  )
}
