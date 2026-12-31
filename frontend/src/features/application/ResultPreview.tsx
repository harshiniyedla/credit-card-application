import { AnimatePresence, motion } from 'framer-motion'
import { FileText } from 'lucide-react'
import { BankCard } from '@/components/shared/BankCard'
import { useAccount } from '@/context/AccountContext'
import { CARD_NAMES, formatMoney } from '@/lib/format'
import { previewScore, resultFor, type ScorePreview } from '@/lib/scorePreview'

/** Shows which card to expect while the form is filled in. A customer who already has a score keeps it. */
export function ResultPreview({ name, salary, cardsHeld }: { name: string; salary: string; cardsHeld: number }) {
  const { score } = useAccount()
  const result = score
    ? resultFor(score.score, 'We already have a score for you, so we use it again')
    : salary === '' && cardsHeld < 2 ? null : previewScore(Number(salary.replaceAll(',', '')), cardsHeld)

  return (
    <section aria-live="polite" className="rounded-2xl border border-line bg-haze p-6 sm:p-8">
      <h2 className="text-lg">Your likely result</h2>
      <p className="text-[#354b63]">You get the real decision when you submit</p>
      <div className="mx-auto my-7 grid aspect-[1.586] w-full max-w-90 place-items-center">
        <AnimatePresence mode="wait">
          <motion.div
            key={result?.card ?? (result ? 'documents' : 'none')}
            className="w-full perspective-[1200px]"
            initial={{ opacity: 0, scale: 0.92 }} animate={{ opacity: 1, scale: 1 }} exit={{ opacity: 0, scale: 0.95 }} transition={{ duration: 0.25 }}
          >
            {result?.card
              ? <div className="transform-[rotateX(8deg)_rotateY(-12deg)_rotateZ(2deg)]"><BankCard type={result.card} name={name || undefined} /></div>
              : <NoCard text={result ? 'Additional documents' : 'Your card appears here'} />}
          </motion.div>
        </AnimatePresence>
      </div>
      <ResultText result={result} />
    </section>
  )
}

function ResultText({ result }: { result: ScorePreview | null }) {
  if (!result) return <p className="text-lg">Add your salary and the cards you hold to see a preview.</p>
  return (
    <>
      <p className="font-display text-[28px] leading-tight font-bold tracking-tight">{result.card ? `${CARD_NAMES[result.card]} card` : 'More documents needed'}</p>
      <dl className="my-4 flex gap-10">
        <div><dt className="text-[#354b63]">Credit limit</dt><dd className="font-display text-2xl font-bold">{result.limit ? formatMoney(result.limit) : 'Not set yet'}</dd></div>
        <div><dt className="text-[#354b63]">Score</dt><dd className="font-display text-2xl font-bold">{result.score}</dd></div>
      </dl>
      <p>{result.reason}.</p>
    </>
  )
}

function NoCard({ text }: { text: string }) {
  return (
    <div className="grid aspect-[1.586] w-full place-items-center rounded-[20px] border-2 border-dashed border-field bg-white/60 text-center font-semibold text-muted">
      <div><FileText className="mx-auto mb-2 size-9" aria-hidden />{text}</div>
    </div>
  )
}
