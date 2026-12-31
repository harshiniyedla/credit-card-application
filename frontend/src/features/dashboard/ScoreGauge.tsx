import { motion } from 'framer-motion'

const TOP_SCORE = 500

/** A half circle that fills up to the score, with the reason beside it. */
export function ScoreGauge({ score, reason }: { score: number; reason: string }) {
  const arc = 'M11 68a55 55 0 0 1 110 0'
  return (
    <div className="flex flex-wrap items-center gap-5">
      <div className="relative w-33 shrink-0" role="img" aria-label={`Score ${score} out of ${TOP_SCORE}`}>
        <svg viewBox="0 0 132 78" fill="none" strokeWidth="12" strokeLinecap="round" aria-hidden>
          <path d={arc} stroke="#cbdaf0" />
          <motion.path d={arc} stroke="#0b7a9e" initial={{ pathLength: 0 }} animate={{ pathLength: score / TOP_SCORE }} transition={{ duration: 1.2 }} />
        </svg>
        <div className="absolute inset-x-0 bottom-0 text-center font-display text-3xl leading-none font-bold">{score}</div>
      </div>
      <p className="min-w-40 flex-1">{reason}.</p>
    </div>
  )
}
