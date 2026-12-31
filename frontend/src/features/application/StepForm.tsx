import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowRight } from 'lucide-react'
import { useEffect, type ReactNode } from 'react'
import { useForm, type DefaultValues, type FieldValues, type Path } from 'react-hook-form'
import type { z } from 'zod'
import { Button } from '@/components/ui/button'

export interface StepProps<Input, Values> {
  values: Input
  /** Keeps what is typed, so Back and the preview always have it */
  onChange: (values: Input) => void
  serverErrors: Record<string, string>
  onNext: (values: Values) => void
  onBack?: () => void
}

/** The same behaviour for each step: check with Zod, keep the answers and show errors from the server. */
export function useStepForm<Input extends FieldValues, Values extends FieldValues>(schema: z.ZodType<Values, Input>, { values, onChange, serverErrors, onNext }: StepProps<Input, Values>) {
  const form = useForm<Input, unknown, Values>({ resolver: zodResolver(schema), defaultValues: values as DefaultValues<Input> })
  const { subscribe, setError, getValues } = form

  useEffect(() => subscribe({ formState: { values: true }, callback: ({ values: typed }) => onChange({ ...typed }) }), [subscribe, onChange])
  useEffect(() => {
    Object.entries(serverErrors).filter(([field]) => field in getValues())
      .forEach(([field, message], i) => setError(field as Path<Input>, { message }, { shouldFocus: i === 0 }))
  }, [serverErrors, setError, getValues])

  return { ...form, submit: form.handleSubmit(onNext) }
}

export function StepFrame({ title, intro, children, submit, onBack }: { title: string; intro: string; children: ReactNode; submit: () => void; onBack?: () => void }) {
  return (
    <form onSubmit={(event) => { event.preventDefault(); submit() }} noValidate className="flex flex-col gap-6">
      <div>
        <h2 className="text-2xl tracking-tight">{title}</h2>
        <p className="mt-1 text-muted">{intro}</p>
      </div>
      {children}
      <div className="flex flex-wrap-reverse justify-between gap-3 border-t border-[#d8e2ee] pt-5.5">
        {onBack ? <Button variant="outline" onClick={onBack}>Back</Button> : <span />}
        <Button type="submit">Save and continue <ArrowRight aria-hidden /></Button>
      </div>
    </form>
  )
}
