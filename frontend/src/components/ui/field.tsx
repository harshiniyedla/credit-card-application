import { useId, useState, type ComponentProps, type ReactNode } from 'react'
import { cn } from '@/lib/utils'

const boxStyle =
  'w-full min-h-13 rounded-xl border border-field bg-white px-4 text-base text-ink placeholder:text-[#5f748b] aria-invalid:border-danger aria-invalid:border-2'

interface Common { label: string; error?: string; hint?: string }

/** Label on top, message below. Screen readers hear the message together with the field. */
function Frame({ id, label, error, hint, children }: Common & { id: string; children: ReactNode }) {
  return (
    <div className="flex min-w-0 flex-col gap-1.5">
      <label htmlFor={id} className="font-semibold">{label}</label>
      {children}
      {(error || hint) && (
        <p id={`${id}-message`} className={cn('text-[15px]', error ? 'font-medium text-danger' : 'text-muted')}>
          {error ?? hint}
        </p>
      )}
    </div>
  )
}

const describe = (id: string, { error, hint }: Partial<Common>) => ({
  id,
  'aria-invalid': error ? true : undefined,
  'aria-describedby': error || hint ? `${id}-message` : undefined,
})

export function TextField({ label, error, hint, className, ...props }: Common & ComponentProps<'input'>) {
  const id = useId()
  return (
    <Frame id={id} label={label} error={error} hint={hint}>
      <input {...describe(id, { error, hint })} className={cn(boxStyle, className)} {...props} />
    </Frame>
  )
}

export function SelectField({ label, error, hint, options, ...props }: Common & ComponentProps<'select'> & { options: Record<string, string> }) {
  const id = useId()
  return (
    <Frame id={id} label={label} error={error} hint={hint}>
      <select {...describe(id, { error, hint })} className={boxStyle} {...props}>
        {Object.entries(options).map(([value, name]) => <option key={value} value={value}>{name}</option>)}
      </select>
    </Frame>
  )
}

/** A hidden text with a Show button, for passwords. */
export function PasswordField({ label, error, hint, ...props }: Common & ComponentProps<'input'>) {
  const id = useId()
  const [visible, setVisible] = useState(false)
  return (
    <Frame id={id} label={label} error={error} hint={hint}>
      <div className="relative">
        <input {...describe(id, { error, hint })} className={cn(boxStyle, 'pr-20')} {...props} type={visible ? 'text' : 'password'} />
        <button
          type="button"
          aria-label={visible ? 'Hide password' : 'Show password'}
          onClick={() => setVisible(!visible)}
          className="absolute top-1 right-1 h-11 min-w-17 rounded-lg text-[15px] font-semibold text-royal hover:bg-mist"
        >
          {visible ? 'Hide' : 'Show'}
        </button>
      </div>
    </Frame>
  )
}

/** Four hidden digits. */
export function PinField(props: Common & ComponentProps<'input'>) {
  return (
    <TextField type="password" inputMode="numeric" maxLength={4} autoComplete="off" placeholder="••••"
      className="text-xl tracking-[0.3em]" {...props} />
  )
}
