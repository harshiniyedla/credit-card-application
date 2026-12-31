import { motion } from 'framer-motion'
import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

/** Title and content of one customer page. */
export function Page({ title, intro, children }: { title: string; intro: string; children: ReactNode }) {
  return (
    <motion.div initial={{ opacity: 0, y: 14 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.45 }} className="flex flex-col gap-5.5">
      <title>{`${title} | Royal Finance`}</title>
      <header>
        <h1 className="text-[30px] leading-tight tracking-tight">{title}</h1>
        <p className="mt-1 text-muted">{intro}</p>
      </header>
      {children}
    </motion.div>
  )
}

export function Panel({ title, children, className }: { title?: string; children: ReactNode; className?: string }) {
  return (
    <section className={cn('panel min-w-0 p-6', className)}>
      {title && <h2 className="mb-4.5 text-lg leading-snug">{title}</h2>}
      {children}
    </section>
  )
}

/** Name on the left, value on the right. */
export function Facts({ rows }: { rows: [string, ReactNode][] }) {
  return (
    <dl className="divide-y divide-[#d8e2ee]">
      {rows.map(([name, value]) => (
        <div key={name} className="flex justify-between gap-4 py-2.5">
          <dt className="text-muted">{name}</dt>
          <dd className="min-w-0 text-right font-semibold break-words">{value}</dd>
        </div>
      ))}
    </dl>
  )
}

/** Shown when there is nothing here yet, with the next thing to do. */
export function EmptyState({ title, text, action }: { title: string; text: string; action?: { name: string; to: string } }) {
  return (
    <section className="flex flex-col items-center gap-4 rounded-3xl border border-line bg-haze px-6 py-16 text-center">
      <h2 className="text-[32px] leading-tight tracking-tight text-balance">{title}</h2>
      <p className="max-w-115 text-lg text-[#354b63]">{text}</p>
      {action && <Button asChild className="mt-2"><Link to={action.to}>{action.name}</Link></Button>}
    </section>
  )
}
