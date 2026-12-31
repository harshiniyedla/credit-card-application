import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowRight } from 'lucide-react'
import { useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { Navigate } from 'react-router-dom'
import { setUpPin } from '@/api/cards'
import { Page } from '@/components/layout/Page'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { PinField, TextField } from '@/components/ui/field'
import { useAccount } from '@/context/AccountContext'
import { CardDetailsOnce } from '@/features/card/CardDetailsOnce'
import { NoCardYet } from '@/features/card/CardPage'
import { PinDone } from '@/features/pin/PinDone'
import { PinLayout } from '@/features/pin/PinLayout'
import { useProblem } from '@/hooks/useProblem'
import { formatCardNumber } from '@/lib/format'
import { pinSetupSchema, type PinSetupInput, type PinSetupValues } from '@/schemas/pin'

const EMPTY: PinSetupInput = { cardNumber: '', firstTimePin: '', documentNumber: '', newPin: '', confirmPin: '' }

/** First time: prove that the card is yours, then choose your own PIN. */
export function PinSetupPage() {
  const { card, application, reload, setDetails } = useAccount()
  const [done, setDone] = useState(false)
  const { register, handleSubmit, setError, reset, control, formState: { errors, isSubmitting } } = useForm<PinSetupInput, unknown, PinSetupValues>({
    resolver: zodResolver(pinSetupSchema),
    defaultValues: EMPTY,
  })
  const [firstTimePin, newPin, confirmPin] = useWatch({ control, name: ['firstTimePin', 'newPin', 'confirmPin'] })
  const problem = useProblem(setError, ['cardNumber', 'firstTimePin', 'documentNumber', 'newPin', 'confirmPin'])
  const cardNumberField = register('cardNumber')

  const submit = handleSubmit(async (form) => {
    problem.clear()
    try {
      await setUpPin(form)
      // Forget every secret as soon as it is no longer needed.
      reset(EMPTY)
      setDetails(null)
      setDone(true)
      await reload()
    } catch (error) {
      problem.show(error)
    }
  })

  if (done) return <Page title="Set your PIN" intro="All done"><PinDone title="Your card is active" text="Your new PIN is saved, and the change is recorded in your audit history." /></Page>
  if (!card) return <NoCardYet title="Set your PIN" waiting={application?.status === 'SUBMITTED' || application?.status === 'APPROVED'} />
  if (card.status === 'ACTIVE') return <Navigate to="/card/pin-change" replace />

  return (
    <Page title="Set your PIN" intro="Confirm the card is yours, then choose a PIN only you know">
      <CardDetailsOnce />
      <PinLayout card={card} oldPin={firstTimePin} oldPinName="first-time PIN" newPin={newPin} confirmPin={confirmPin}>
        <form onSubmit={submit} noValidate className="flex flex-col gap-5.5">
          <h2 className="text-lg">Confirm your card</h2>
          <TextField
            label="Card number" inputMode="numeric" autoComplete="off" placeholder="0000 0000 0000 0000" error={errors.cardNumber?.message} {...cardNumberField}
            onChange={(event) => {
              event.target.value = formatCardNumber(event.target.value)
              return cardNumberField.onChange(event)
            }}
          />
          <div className="grid gap-5.5 sm:grid-cols-2">
            <PinField label="First-time PIN" error={errors.firstTimePin?.message} {...register('firstTimePin')} />
            <TextField label="Identity document ID" autoComplete="off" spellCheck={false} placeholder="As on your application" error={errors.documentNumber?.message} {...register('documentNumber')} />
          </div>
          <h2 className="border-t border-[#d8e2ee] pt-5.5 text-lg">Choose a new PIN</h2>
          <div className="grid gap-5.5 sm:grid-cols-2">
            <PinField label="New PIN" error={errors.newPin?.message} {...register('newPin')} />
            <PinField label="Confirm new PIN" error={errors.confirmPin?.message} {...register('confirmPin')} />
          </div>
          {problem.message && <Notice kind="error">{problem.message}</Notice>}
          <Button type="submit" busy={isSubmitting} className="self-end">Save my PIN {!isSubmitting && <ArrowRight aria-hidden />}</Button>
        </form>
      </PinLayout>
    </Page>
  )
}
