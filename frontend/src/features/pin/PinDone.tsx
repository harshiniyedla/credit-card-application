import { motion } from 'framer-motion'
import { Check } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'

export function PinDone({ title, text }: { title: string; text: string }) {
  return (
    <motion.section role="status" initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} className="flex min-h-125 flex-col items-center justify-center gap-5 rounded-3xl border border-line bg-haze px-6 py-12 text-center">
      <motion.span initial={{ scale: 0 }} animate={{ scale: 1 }} transition={{ type: 'spring', stiffness: 200, damping: 14, delay: 0.15 }} className="grid size-21 place-items-center rounded-full bg-good text-white shadow-lift">
        <Check className="size-10" strokeWidth={2.6} aria-hidden />
      </motion.span>
      <h2 className="text-[38px] leading-tight tracking-tight">{title}</h2>
      <p className="max-w-105 text-lg text-[#354b63]">{text}</p>
      <Button asChild><Link to="/dashboard">Go to dashboard</Link></Button>
    </motion.section>
  )
}
