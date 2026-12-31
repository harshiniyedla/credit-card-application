import { Check, CreditCard, FileText, LockKeyhole, type LucideIcon } from 'lucide-react'
import { Facts, Page, Panel } from '@/components/layout/Page'
import { useAccount } from '@/context/AccountContext'
import { Hero } from '@/features/dashboard/Hero'
import { ProgressSteps } from '@/features/dashboard/ProgressSteps'
import { ScoreGauge } from '@/features/dashboard/ScoreGauge'
import { CARD_NAMES, formatExpiry, formatMoment, formatMoney, STATUS_NAMES } from '@/lib/format'

export function DashboardPage() {
  const { application, totalApplications, score, card, profile } = useAccount()
  const firstName = profile?.fullName.split(' ')[0]

  return (
    <Page
      title={firstName ? `${greeting()}, ${firstName}` : 'Welcome to Royal Finance'}
      intro={application ? `Application ${application.referenceNo}, submitted ${lowerFirst(formatMoment(application.submittedAt))}` : 'Your card, score and applications will appear here'}
    >
      <section className="overflow-hidden rounded-3xl border border-line bg-haze shadow-panel">
        <Hero />
        <dl className="grid gap-px border-t border-line bg-line sm:grid-cols-2 xl:grid-cols-4">
          <Fact name="Credit limit" value={card ? formatMoney(card.creditLimit) : 'Not set yet'} note={card ? 'Full limit available' : 'Set when your card is approved'} />
          <Fact name="Credit score" value={score ? String(score.score) : 'Not yet'} note={score ? scoreNote(score.score) : 'Worked out when you apply'} />
          <Fact name="Application status" value={application ? STATUS_NAMES[application.status] : 'None yet'} note={application?.decidedAt ? formatMoment(application.decidedAt) : application ? 'Waiting for your score' : 'Apply to get started'} />
          <Fact name="Total applications" value={String(totalApplications)} note={application?.status === 'SUBMITTED' ? 'One is waiting for a decision' : 'None waiting for a decision'} />
        </dl>
      </section>

      {application && (
        <div className="grid gap-5.5 xl:grid-cols-[1.7fr_1fr]">
          <ProgressSteps application={application} card={card} />
          <Panel title="How you got your score">
            {score ? <ScoreGauge score={score.score} reason={score.reason} /> : <p className="text-muted">Your score appears here in a moment.</p>}
          </Panel>
        </div>
      )}

      {application && (
        <div className="grid gap-5.5 md:grid-cols-2 xl:grid-cols-3">
          {card && (
            <Panel title="Card details">
              <Facts rows={[
                ['Card type', CARD_NAMES[card.cardType]],
                ['Card number', `Ends in ${card.maskedNumber.slice(-4)}`],
                ['Expires', formatExpiry(card.expiryDate)],
                ['Status', card.status === 'ACTIVE' ? 'Active' : 'Waiting for PIN'],
              ]} />
            </Panel>
          )}
          <Panel title="Recent activity">
            <ul className="flex flex-col gap-4">
              {card?.status === 'ACTIVE' && <Activity Icon={LockKeyhole} text="PIN set, card is active" note="Your card is ready" />}
              {card && <Activity Icon={CreditCard} text="Card created" note={`${CARD_NAMES[card.cardType]} card`} />}
              {application.decidedAt && <Activity Icon={Check} text={application.status === 'APPROVED' ? 'Application approved' : 'Documents requested'} note={formatMoment(application.decidedAt)} />}
              <Activity Icon={FileText} text="Application submitted" note={formatMoment(application.submittedAt)} />
            </ul>
          </Panel>
          {card?.status === 'PENDING_PIN' && (
            <section className="rounded-2xl bg-mist p-6">
              <h2 className="mb-4 text-lg">Notifications</h2>
              <div className="flex gap-3">
                <span className="grid size-10.5 shrink-0 place-items-center rounded-xl bg-brand"><LockKeyhole className="size-5" aria-hidden /></span>
                <div>
                  <p className="font-semibold">Your first-time PIN is waiting</p>
                  <p className="text-[#354b63]">Change it before you use the card. Three wrong tries lock it for 15 minutes.</p>
                </div>
              </div>
            </section>
          )}
        </div>
      )}
    </Page>
  )
}

function Fact({ name, value, note }: { name: string; value: string; note: string }) {
  return (
    <div className="bg-[#fcfdff] px-6 py-5">
      <dt className="text-[15px] text-muted">{name}</dt>
      <dd>
        <span className="block font-display text-[28px] leading-tight font-bold tracking-tight">{value}</span>
        <span className="text-sm text-muted">{note}</span>
      </dd>
    </div>
  )
}

function Activity({ Icon, text, note }: { Icon: LucideIcon; text: string; note: string }) {
  return (
    <li className="flex items-center gap-3">
      <span className="grid size-10.5 shrink-0 place-items-center rounded-xl bg-mist text-royal"><Icon className="size-5" aria-hidden /></span>
      <div className="leading-snug">
        <p className="font-semibold">{text}</p>
        <p className="text-sm text-muted">{note}</p>
      </div>
    </li>
  )
}

function greeting() {
  const hour = new Date().getHours()
  if (hour < 12) return 'Good morning'
  return hour < 18 ? 'Good afternoon' : 'Good evening'
}

const lowerFirst = (text: string) => text.charAt(0).toLowerCase() + text.slice(1)

function scoreNote(score: number) {
  if (score === 500) return 'Top score band'
  return score === 50 ? 'Documents are needed' : 'Out of 500'
}
