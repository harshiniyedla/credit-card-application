import { ChevronRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getApplications } from '@/api/applications'
import { toProblem } from '@/api/problem'
import { EmptyState, Page, Panel } from '@/components/layout/Page'
import { LoadingScreen } from '@/components/shared/LoadingScreen'
import { Notice } from '@/components/shared/Notice'
import { StatusPill } from '@/components/shared/StatusPill'
import { Button } from '@/components/ui/button'
import { useAccount } from '@/context/AccountContext'
import { CARD_NAMES, formatMoment, formatMoney } from '@/lib/format'
import type { Application, Page as PageOf } from '@/types/api'

export function ApplicationsPage() {
  const { application } = useAccount()
  const [pageNumber, setPageNumber] = useState(0)
  const [list, setList] = useState<PageOf<Application> | null>(null)
  const [problem, setProblem] = useState<string | null>(null)

  // Loads again when the newest application gets its decision.
  useEffect(() => {
    getApplications(pageNumber).then(setList, (error) => setProblem(toProblem(error).message))
  }, [pageNumber, application?.status])

  return (
    <Page title="My applications" intro="Newest first">
      {problem && <Notice kind="error">{problem}</Notice>}
      {!list && !problem && <LoadingScreen />}
      {list?.totalItems === 0 && <EmptyState title="No applications yet" text="Your applications and their decisions appear here." action={{ name: 'Apply for a card', to: '/apply' }} />}
      {list && list.totalItems > 0 && (
        <Panel className="p-0 sm:p-0">
          <ul className="divide-y divide-[#d8e2ee]">
            {list.items.map((item) => (
              <li key={item.id}>
                <Link to={`/applications/${item.id}`} className="flex flex-wrap items-center gap-x-6 gap-y-2 px-6 py-5 hover:bg-page">
                  <span className="min-w-40 flex-1">
                    <span className="block font-display text-lg font-bold">{item.referenceNo}</span>
                    <span className="text-[15px] text-muted">{formatMoment(item.submittedAt)}</span>
                  </span>
                  <span className="min-w-40 flex-1 font-semibold">
                    {item.cardType && item.creditLimit ? `${CARD_NAMES[item.cardType]}, ${formatMoney(item.creditLimit)}` : 'No card yet'}
                  </span>
                  <StatusPill status={item.status} />
                  <ChevronRight className="size-5 text-muted" aria-hidden />
                </Link>
              </li>
            ))}
          </ul>
        </Panel>
      )}
      {list && list.totalPages > 1 && (
        <div className="flex items-center justify-between">
          <Button variant="outline" disabled={pageNumber === 0} onClick={() => setPageNumber(pageNumber - 1)}>Newer</Button>
          <span className="text-muted">Page {pageNumber + 1} of {list.totalPages}</span>
          <Button variant="outline" disabled={pageNumber + 1 >= list.totalPages} onClick={() => setPageNumber(pageNumber + 1)}>Older</Button>
        </div>
      )}
    </Page>
  )
}
