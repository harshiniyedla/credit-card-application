import { motion } from 'framer-motion'
import { Eye } from 'lucide-react'
import { useState } from 'react'
import { showCardDetailsOnce } from '@/api/cards'
import { toProblem } from '@/api/problem'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { useAccount } from '@/context/AccountContext'
import { formatCardNumber } from '@/lib/format'

/** The card number and first-time PIN. The server shows them once, so the customer must confirm first. */
export function CardDetailsOnce() {
  const { card, details, setDetails, reload } = useAccount()
  const [busy, setBusy] = useState(false)
  const [problem, setProblem] = useState<string | null>(null)

  async function show() {
    setBusy(true)
    setProblem(null)
    try {
      setDetails(await showCardDetailsOnce())
      await reload()
    } catch (error) {
      setProblem(toProblem(error).message)
    } finally {
      setBusy(false)
    }
  }

  if (details) {
    return (
      <motion.section initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} aria-label="Card number and first-time PIN" className="rounded-2xl bg-navy p-6 text-white">
        <dl className="flex flex-wrap gap-x-12 gap-y-4">
          <div><dt className="text-[#bcd0e2]">Card number</dt><dd className="font-display text-2xl font-bold tracking-wide tabular-nums">{formatCardNumber(details.cardNumber)}</dd></div>
          <div><dt className="text-[#bcd0e2]">First-time PIN</dt><dd className="font-display text-2xl font-bold tracking-[0.2em] tabular-nums">{details.firstTimePin}</dd></div>
        </dl>
        <p className="mt-4 text-[15px] text-[#d3e2f0]">Write these down now. They disappear when you refresh the page or sign out, and we cannot show them again.</p>
      </motion.section>
    )
  }
  if (!card?.detailsAvailable) return null
  return (
    <section className="rounded-2xl bg-mist p-6">
      <h2 className="text-lg">See your card number and first-time PIN</h2>
      <p className="mt-1 mb-4 text-[#354b63]">You can do this only once, and you need both to set your PIN. Have something ready to write them down.</p>
      {problem && <Notice kind="error" className="mb-4">{problem}</Notice>}
      <Button variant="outline" onClick={show} busy={busy}><Eye aria-hidden /> Show them now</Button>
    </section>
  )
}
