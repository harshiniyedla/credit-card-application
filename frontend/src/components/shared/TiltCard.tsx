import { motion, useReducedMotion, useSpring } from 'framer-motion'
import type { PointerEvent, ReactNode } from 'react'

const REST = { x: -9, y: 5 }

/** Tilts what is inside towards the mouse. With "back", the card can be turned over. */
export function TiltCard({ children, back, turned = false }: { children: ReactNode; back?: ReactNode; turned?: boolean }) {
  const calm = useReducedMotion()
  const rotateX = useSpring(REST.y, { stiffness: 120, damping: 16 })
  const rotateY = useSpring(REST.x, { stiffness: 120, damping: 16 })

  function follow(event: PointerEvent<HTMLDivElement>) {
    if (calm || event.pointerType !== 'mouse') return
    const box = event.currentTarget.getBoundingClientRect()
    rotateY.set(((event.clientX - box.left) / box.width - 0.5) * 24)
    rotateX.set((0.5 - (event.clientY - box.top) / box.height) * 18)
  }

  function rest() {
    rotateX.set(REST.y)
    rotateY.set(REST.x)
  }

  return (
    <div className="perspective-[1300px]" onPointerMove={follow} onPointerLeave={rest}>
      <motion.div className="transform-3d" style={{ rotateX, rotateY }}>
        <motion.div className="relative transform-3d" initial={false} animate={{ rotateY: turned ? 180 : 0 }} transition={{ duration: 0.6 }}>
          <div className="backface-hidden" aria-hidden={turned}>{children}</div>
          {back && <div className="absolute inset-0 rotate-y-180 backface-hidden" aria-hidden={!turned}>{back}</div>}
        </motion.div>
      </motion.div>
    </div>
  )
}
