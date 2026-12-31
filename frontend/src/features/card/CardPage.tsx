import { Link } from 'react-router-dom'
import { EmptyState, Facts, Page, Panel } from '@/components/layout/Page'
import { BankCard } from '@/components/shared/BankCard'
import { TiltCard } from '@/components/shared/TiltCard'
import { Button } from '@/components/ui/button'
import { useAccount } from '@/context/AccountContext'
import { CardDetailsOnce } from '@/features/card/CardDetailsOnce'
import { CARD_NAMES, formatExpiry, formatMoney } from '@/lib/format'

export function CardPage() {
  const { card, profile, application } = useAccount()
  if (!card) return <NoCardYet waiting={application?.status === 'SUBMITTED' || application?.status === 'APPROVED'} title="My card" />

  const active = card.status === 'ACTIVE'
  return (
    <Page title="My card" intro={`${CARD_NAMES[card.cardType]} card, ends in ${card.maskedNumber.slice(-4)}`}>
      <div className="grid items-start gap-5.5 xl:grid-cols-2">
        <section className="rounded-3xl border border-line bg-haze px-6 py-12">
          <div className="mx-auto max-w-105">
            <TiltCard>
              <BankCard type={card.cardType} name={profile?.fullName} number={`•••• •••• •••• ${card.maskedNumber.slice(-4)}`} expiry={formatExpiry(card.expiryDate)} />
            </TiltCard>
          </div>
        </section>
        <div className="flex flex-col gap-5.5">
          <Panel title="Card details">
            <Facts rows={[
              ['Card type', CARD_NAMES[card.cardType]],
              ['Card number', card.maskedNumber.replaceAll('*', '•')],
              ['Credit limit', formatMoney(card.creditLimit)],
              ['Expires', formatExpiry(card.expiryDate)],
              ['Status', active ? 'Active' : 'Waiting for PIN'],
            ]} />
            <Button asChild variant={active ? 'outline' : 'primary'} className="mt-4">
              <Link to={active ? '/card/pin-change' : '/card/pin-setup'}>{active ? 'Change my PIN' : 'Set up my PIN'}</Link>
            </Button>
          </Panel>
          {!active && <CardDetailsOnce />}
        </div>
      </div>
    </Page>
  )
}

/** Shared by the card and PIN pages while there is no card. */
export function NoCardYet({ waiting, title }: { waiting: boolean; title: string }) {
  return (
    <Page title={title} intro="You need a card first">
      {waiting
        ? <EmptyState title="Your card is on its way" text="We are still working on your application. This usually takes a few seconds." action={{ name: 'See the progress', to: '/dashboard' }} />
        : <EmptyState title="You do not have a card yet" text="Apply for one. If you are approved, it appears here right away." action={{ name: 'Apply for a card', to: '/apply' }} />}
    </Page>
  )
}
