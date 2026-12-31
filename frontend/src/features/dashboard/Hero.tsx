import { ArrowRight, LoaderCircle, RefreshCw } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { BankCard } from '@/components/shared/BankCard'
import { TiltCard } from '@/components/shared/TiltCard'
import { Button } from '@/components/ui/button'
import { useAccount } from '@/context/AccountContext'
import { CARD_NAMES, formatExpiry } from '@/lib/format'
import type { Card } from '@/types/api'

/** The big message at the top: always the one thing the customer should do or know next. */
export function Hero() {
  const { application, card } = useAccount()

  if (card) return <CardHero card={card} />
  if (!application) {
    return (
      <Message title="Find out which card you get" text="One short form with your personal, employment and identity details. You get your decision right away.">
        <Button asChild><Link to="/apply">Apply for a card <ArrowRight aria-hidden /></Link></Button>
      </Message>
    )
  }
  if (application.status === 'DOCUMENTS_REQUIRED') {
    return (
      <Message title="We need more documents" text={`Your score is ${application.creditScore}, so we need additional documents before we can decide. Sending documents is not part of this demonstration.`}>
        <Button asChild variant="outline"><Link to={`/applications/${application.id}`}>See my application</Link></Button>
      </Message>
    )
  }
  return (
    <Message
      title={application.status === 'SUBMITTED' ? 'We are working out your score' : 'We are creating your card'}
      text="This usually takes a few seconds. The page updates by itself."
    >
      <LoaderCircle className="size-9 animate-spin text-royal" aria-hidden />
    </Message>
  )
}

function Message({ title, text, children }: { title: string; text: string; children: ReactNode }) {
  return (
    <div role="status" className="flex min-h-75 flex-col items-start justify-center px-6 py-10 sm:px-12">
      <h2 className="text-[34px] leading-[1.08] tracking-tight text-balance sm:text-[42px]">{title}</h2>
      <p className="mt-3.5 mb-6.5 max-w-130 text-lg text-[#354b63]">{text}</p>
      {children}
    </div>
  )
}

function CardHero({ card }: { card: Card }) {
  const { profile } = useAccount()
  const [turned, setTurned] = useState(false)
  const active = card.status === 'ACTIVE'
  const name = CARD_NAMES[card.cardType]
  return (
    <div className="grid items-center gap-9 px-6 py-10 sm:px-12 lg:grid-cols-[1.2fr_1fr]">
      <div>
        <h2 className="text-[34px] leading-[1.08] tracking-tight text-balance sm:text-[42px]">{active ? `Your ${name} card is active` : `Your ${name} card is ready`}</h2>
        <p className="mt-3.5 mb-6.5 max-w-125 text-lg text-[#354b63]">
          {active
            ? 'Your own PIN is set. You can change it at any time.'
            : 'Choose your own PIN to activate it. You need your card number, first-time PIN and identity document ID.'}
        </p>
        <div className="flex flex-wrap gap-3">
          <Button asChild>
            {active
              ? <Link to="/card">See my card <ArrowRight aria-hidden /></Link>
              : <Link to="/card/pin-setup">Set up my PIN <ArrowRight aria-hidden /></Link>}
          </Button>
          <Button variant="outline" onClick={() => setTurned(!turned)}><RefreshCw aria-hidden /> Turn card over</Button>
        </div>
      </div>
      <div className="mx-auto w-full max-w-100">
        <TiltCard turned={turned} back={<CardBack />}>
          <BankCard type={card.cardType} name={profile?.fullName} number={`•••• •••• •••• ${card.maskedNumber.slice(-4)}`} expiry={formatExpiry(card.expiryDate)} />
        </TiltCard>
      </div>
    </div>
  )
}

function CardBack() {
  return (
    <div className="h-full overflow-hidden rounded-[20px] bg-ink text-white shadow-[0_26px_50px_rgb(6_24_44/0.38)]">
      <div className="mt-6 h-11 bg-[#04131f]" />
      <div className="px-6 py-5">
        <p className="font-display text-lg font-bold">Your details stay hidden</p>
        <p className="mt-1.5 text-[15px] text-[#d3e2f0]">The full number is shown only once. This is a demo card with no real value.</p>
      </div>
    </div>
  )
}
