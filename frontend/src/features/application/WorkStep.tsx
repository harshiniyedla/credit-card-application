import { Minus, Plus } from 'lucide-react'
import { useWatch } from 'react-hook-form'
import { Button } from '@/components/ui/button'
import { SelectField, TextField } from '@/components/ui/field'
import { StepFrame, useStepForm, type StepProps } from '@/features/application/StepForm'
import { EMPLOYMENT_NAMES, formatSalary } from '@/lib/format'
import { workSchema, type WorkInput, type WorkValues } from '@/schemas/application'

const SLIDER_MAX = 300_000
const MAX_CARDS = 99

export function WorkStep(props: StepProps<WorkInput, WorkValues>) {
  const { register, submit, setValue, control, formState: { errors } } = useStepForm(workSchema, props)
  const [type, salary, cards] = useWatch({ control, name: ['employmentType', 'annualSalary', 'existingCardCount'] })
  const salaryField = register('annualSalary')
  const setCards = (count: number) => setValue('existingCardCount', Math.min(MAX_CARDS, Math.max(0, count)))

  return (
    <StepFrame title="Tell us about your work" intro="Your salary and the cards you hold decide your score." submit={submit} onBack={props.onBack}>
      <div className="grid gap-5.5 sm:grid-cols-2">
        <SelectField label="Employment type" options={EMPLOYMENT_NAMES} error={errors.employmentType?.message} {...register('employmentType')} />
        {type !== 'RETIRED' && (
          <TextField label={type === 'SALARIED' ? 'Employer name' : 'Business name (optional)'} autoComplete="organization" error={errors.employerName?.message} {...register('employerName')} />
        )}
      </div>
      <div className="flex flex-col gap-3">
        <TextField
          label="Annual salary in US dollars"
          inputMode="decimal"
          autoComplete="off"
          placeholder="0"
          className="font-display text-[22px] font-bold"
          error={errors.annualSalary?.message}
          {...salaryField}
          onChange={(event) => {
            event.target.value = formatSalary(event.target.value)
            return salaryField.onChange(event)
          }}
        />
        <input
          type="range" aria-label="Annual salary slider" min={0} max={SLIDER_MAX} step={5000}
          value={Math.min(SLIDER_MAX, Number(salary.replaceAll(',', '')) || 0)}
          onChange={(event) => setValue('annualSalary', formatSalary(event.target.value), { shouldValidate: true })}
          className="h-7 w-full accent-royal"
        />
      </div>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="font-semibold" id="cards-held">Credit cards you already hold</p>
          <p className="text-[15px] text-muted">Include cards from every bank</p>
        </div>
        <div className="flex items-center gap-4" role="group" aria-labelledby="cards-held">
          <Button variant="outline" size="square" aria-label="One card fewer" disabled={cards === 0} onClick={() => setCards(cards - 1)}><Minus aria-hidden /></Button>
          <output className="min-w-8 text-center font-display text-2xl font-bold">{cards}</output>
          <Button variant="outline" size="square" aria-label="One card more" disabled={cards === MAX_CARDS} onClick={() => setCards(cards + 1)}><Plus aria-hidden /></Button>
        </div>
      </div>
    </StepFrame>
  )
}
