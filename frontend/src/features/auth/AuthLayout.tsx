import { motion } from 'framer-motion'
import { ShieldCheck } from 'lucide-react'
import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { CardStack } from '@/components/shared/CardStack'
import { Logo } from '@/components/shared/Logo'

/** Cards on the left, form on the right. On a phone only the form is shown. */
export function AuthLayout({ title, intro, children, footer }: { title: string; intro: string; children: ReactNode; footer: ReactNode }) {
  return (
    <main className="flex min-h-dvh flex-col lg:flex-row">
      <title>{`${title} | Royal Finance`}</title>
      <section className="flex flex-col justify-between gap-5 border-line bg-haze px-6 py-5 lg:flex-[1.35] lg:overflow-hidden lg:border-r lg:px-13 lg:py-11">
        <Link to="/" aria-label="Royal Finance, home page" className="self-start rounded-lg"><Logo /></Link>
        <CardStack className="hidden h-125 lg:block" />
        <div className="hidden max-w-130 lg:block">
          <p className="font-display text-[46px] leading-[1.08] font-bold tracking-tight text-balance">Apply, get your decision, set your PIN</p>
          <p className="mt-3.5 text-lg text-balance text-[#354b63]">Platinum, Gold and Visa cards with limits from $10,000 to $40,000.</p>
        </div>
      </section>
      <section className="grid flex-1 place-items-center px-6 py-10 lg:px-8">
        <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.5 }} className="flex w-full max-w-100 flex-col gap-5.5">
          <div>
            <h1 className="text-[34px] leading-tight tracking-tight">{title}</h1>
            <p className="mt-2 text-muted">{intro}</p>
          </div>
          {children}
          <div className="flex gap-3 rounded-xl bg-mist px-4 py-3.5 text-[15px]">
            <ShieldCheck className="mt-0.5 size-5 shrink-0 text-royal" aria-hidden />
            You are signed out after 15 minutes without activity.
          </div>
          <p className="text-muted">{footer}</p>
        </motion.div>
      </section>
    </main>
  )
}
