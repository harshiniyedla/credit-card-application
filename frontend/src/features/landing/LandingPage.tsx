import { motion } from 'framer-motion'
import { ArrowRight, Clock, CreditCard, FileText, Gauge, LockKeyhole, ShieldCheck, type LucideIcon } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { CARD_COLORS, EngravedLines } from '@/components/shared/BankCard'
import { CardStack } from '@/components/shared/CardStack'
import { Logo } from '@/components/shared/Logo'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/context/AuthContext'
import { TryDemo } from '@/features/landing/TryDemo'
import { CARD_NAMES } from '@/lib/format'
import { cn } from '@/lib/utils'
import type { CardType } from '@/types/api'

const CARDS: { type: CardType; limit: string; rule: string }[] = [
  { type: 'PLATINUM', limit: '$40,000', rule: 'Salary above $200,000' },
  { type: 'GOLD', limit: '$20,000', rule: 'You hold two or more cards' },
  { type: 'VISA', limit: '$10,000', rule: 'Salary from $50,000 to $200,000' },
]
const STEPS: [LucideIcon, string, string][] = [
  [FileText, 'Apply', 'Add your personal, employment and identity details.'],
  [Gauge, 'Get your score', 'We reuse your existing score or work out a new one.'],
  [CreditCard, 'Receive your card', 'Once approved, your card number and first-time PIN are created.'],
  [LockKeyhole, 'Set your PIN', 'Confirm your details, then choose a PIN only you know.'],
]
const SAFETY: [LucideIcon, string, string][] = [
  [CreditCard, 'Hidden card numbers', 'After you have seen your card number once, only the last four digits are shown.'],
  [LockKeyhole, 'Scrambled PINs', 'PINs and passwords are never stored as plain text.'],
  [Clock, 'Automatic sign out', 'Your session ends after 15 minutes without activity.'],
  [ShieldCheck, 'Recorded changes', 'Every PIN change is saved in an audit history.'],
]
const QUESTIONS = [
  ['What if my salary is below $50,000?', 'We ask for additional documents before a decision is made, unless you already hold two or more cards.'],
  ['I already have a credit score. Is it used?', 'Yes. If we have a score for you, we use it. If not, we work one out from your salary and the cards you hold.'],
  ['What do I need to set my PIN?', 'Your card number, your first-time PIN and the identity document ID from your application.'],
]
const WIDTH = 'mx-auto max-w-328 border-line lg:border-x'

export function LandingPage() {
  const { user } = useAuth()
  const start = user ? '/apply' : '/register'
  return (
    <div className="overflow-x-clip">
      <title>Royal Finance | Find the card that fits you</title>
      <Hero start={start} loggedIn={user !== null} />
      <main>
        <HowItWorks />
        <Security start={start} />
        <Questions />
      </main>
    </div>
  )
}

function Hero({ start, loggedIn }: { start: string; loggedIn: boolean }) {
  const [selected, setSelected] = useState<CardType>('PLATINUM')
  return (
    <div className="border-b border-line bg-haze-hero">
      <div className={WIDTH}>
        <header className="flex items-center justify-between gap-4 border-b border-line px-6 py-5 lg:px-8">
          <Logo />
          <nav aria-label="Main" className="hidden gap-1.5 md:flex">
            {[['How it works', '#how'], ['Cards and limits', '#limits'], ['Security', '#security']].map(([name, href]) => (
              <a key={href} href={href} className="flex min-h-11 items-center rounded-lg px-3.5 font-semibold text-navy hover:bg-mist">{name}</a>
            ))}
          </nav>
          <Button asChild variant="outline" className="shrink-0">
            {loggedIn ? <Link to="/dashboard">Dashboard</Link> : <Link to="/login">Sign in</Link>}
          </Button>
        </header>
        <div className="grid items-center gap-6 px-6 pt-10 pb-12 lg:px-8 xl:grid-cols-[1.1fr_1.3fr_1fr]">
          <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.6 }}>
            <h1 className="text-[clamp(42px,4.4vw,62px)] leading-[1.03] tracking-[-0.035em] text-balance">Find the card that fits you</h1>
            <p className="mt-5.5 mb-8 max-w-105 text-[19px] text-[#354b63]">One short form. Your score, card and limit are clear from the start.</p>
            <div className="flex flex-wrap gap-3">
              <Button asChild size="large"><Link to={start}>Apply for a card <ArrowRight aria-hidden /></Link></Button>
              <TryDemo />
            </div>
          </motion.div>
          <CardStack selected={selected} className="h-105 max-sm:scale-80 sm:h-150" />
          <div id="limits" className="flex flex-col gap-3">
            <h2 className="sr-only">Cards and limits</h2>
            {CARDS.map(({ type, limit, rule }) => (
              <button
                key={type}
                type="button"
                aria-pressed={type === selected}
                onClick={() => setSelected(type)}
                className={cn('flex w-full items-center gap-4 rounded-2xl border px-4.5 py-4 text-left transition duration-200 hover:-translate-x-1 hover:shadow-lift',
                  type === selected ? 'border-royal bg-white shadow-lift' : 'border-line bg-white/60')}
              >
                <span className={cn('h-7.5 w-11.5 shrink-0 rounded-md shadow-md', CARD_COLORS[type])} />
                <span className="min-w-0 flex-1">
                  <span className="flex justify-between gap-2.5 font-display text-[19px] font-bold">
                    <span>{CARD_NAMES[type]}</span><span>{limit}</span>
                  </span>
                  <span className="mt-0.5 block text-[15px] text-muted">{rule}</span>
                </span>
              </button>
            ))}
            <p className="mx-1 mt-1 text-[15px] text-[#354b63]">Below $50,000, we ask for more documents first.</p>
          </div>
        </div>
      </div>
    </div>
  )
}

function HowItWorks() {
  return (
    <section id="how" className="border-b border-line">
      <div className={WIDTH}>
        <h2 className="border-b border-line px-6 pt-14 pb-10 text-[32px] leading-tight tracking-tight sm:text-[40px] lg:px-7">From form to card in four steps</h2>
        <ol className="grid gap-px bg-line sm:grid-cols-2 lg:grid-cols-4">
          {STEPS.map(([Icon, title, text], i) => (
            <motion.li key={title} initial={{ opacity: 0, y: 16 }} whileInView={{ opacity: 1, y: 0 }} viewport={{ once: true }} transition={{ delay: i * 0.08 }} className="bg-white px-6 pt-8 pb-9 lg:px-7">
              <span className={cn('grid size-14 place-items-center rounded-2xl shadow-lift', i === STEPS.length - 1 ? 'bg-brand text-ink' : 'bg-white text-royal')}>
                <Icon className="size-6" aria-hidden />
              </span>
              <h3 className="mt-6 mb-1.5 text-[21px] leading-tight">{title}</h3>
              <p className="text-muted">{text}</p>
            </motion.li>
          ))}
        </ol>
      </div>
    </section>
  )
}

function Security({ start }: { start: string }) {
  return (
    <section id="security" className="relative overflow-hidden bg-royal text-white">
      <EngravedLines opacity={0.09} />
      <div className="relative mx-auto grid max-w-328 items-center gap-12 px-6 py-19 lg:grid-cols-[1fr_1.3fr] lg:gap-18 lg:px-8">
        <div>
          <h2 className="text-[38px] leading-[1.06] tracking-tight text-balance sm:text-[46px]">Your details stay yours</h2>
          <p className="mt-4.5 mb-7.5 max-w-107 text-lg text-[#dce7fa]">Security is part of every step, from your first sign in to every PIN change.</p>
          <Button asChild><Link to={start}>Start my application <ArrowRight aria-hidden /></Link></Button>
        </div>
        <ul className="grid gap-8.5 sm:grid-cols-2">
          {SAFETY.map(([Icon, title, text]) => (
            <li key={title} className="flex gap-4">
              <span className="grid size-11.5 shrink-0 place-items-center rounded-xl bg-[#2259cc]"><Icon className="size-5.5" aria-hidden /></span>
              <div>
                <h3 className="text-[19px]">{title}</h3>
                <p className="mt-1 text-[#dce7fa]">{text}</p>
              </div>
            </li>
          ))}
        </ul>
      </div>
    </section>
  )
}

function Questions() {
  return (
    <section className={cn(WIDTH, 'grid gap-8 px-6 py-16 lg:grid-cols-[1fr_2fr] lg:gap-18 lg:px-8')}>
      <h2 className="text-[32px] leading-tight tracking-tight sm:text-[40px]">Good to know</h2>
      <div>
        {QUESTIONS.map(([question, answer], i) => (
          <details key={question} open={i === 0} className="border-t border-line">
            <summary className="py-4.5 font-display text-[19px] font-bold">{question}</summary>
            <p className="mb-5 max-w-150 text-muted">{answer}</p>
          </details>
        ))}
      </div>
    </section>
  )
}
