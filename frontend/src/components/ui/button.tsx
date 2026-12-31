import { cva, type VariantProps } from 'class-variance-authority'
import { LoaderCircle } from 'lucide-react'
import { Slot } from 'radix-ui'
import type { ComponentProps } from 'react'
import { cn } from '@/lib/utils'

const buttonVariants = cva(
  'inline-flex min-h-12 items-center justify-center gap-2.5 rounded-xl px-5.5 text-base transition duration-200 disabled:opacity-60 [&_svg]:size-5 [&_svg]:shrink-0',
  {
    variants: {
      variant: {
        primary: 'bg-brand font-bold text-ink shadow-brand hover:not-disabled:-translate-y-0.5',
        outline: 'border border-field bg-white font-semibold text-navy hover:not-disabled:bg-mist',
      },
      size: { default: '', large: 'min-h-14 px-7 text-[17px]', square: 'size-12 px-0' },
    },
    defaultVariants: { variant: 'primary', size: 'default' },
  },
)

interface Props extends ComponentProps<'button'>, VariantProps<typeof buttonVariants> {
  /** Puts the button style on the child, for example a link */
  asChild?: boolean
  /** Shows a spinner and blocks a second click */
  busy?: boolean
}

export function Button({ className, variant, size, asChild, busy, children, ...props }: Props) {
  const style = cn(buttonVariants({ variant, size }), className)
  if (asChild) return <Slot.Root className={style} {...props}>{children}</Slot.Root>
  return (
    <button type="button" className={style} disabled={busy} aria-busy={busy} {...props}>
      {children}
      {busy && <LoaderCircle className="animate-spin" aria-hidden />}
    </button>
  )
}
