import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowRight } from 'lucide-react'
import { useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { Navigate } from 'react-router-dom'
import { changePin } from '@/api/cards'
import { Page } from '@/components/layout/Page'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { PinField } from '@/components/ui/field'
import { useAccount } from '@/context/AccountContext'
import { NoCardYet } from '@/features/card/CardPage'
import { PinDone } from '@/features/pin/PinDone'
import { PinLayout } from '@/features/pin/PinLayout'
import { useProblem } from '@/hooks/useProblem'
import { pinChangeSchema, type PinChangeForm } from '@/schemas/pin'

const EMPTY: PinChangeForm = { currentPin: '', newPin: '', confirmPin: '' }

export function PinChangePage() {
  const { card, application } = useAccount()
  const [done, setDone] = useState(false)
  const { register, handleSubmit, setError, reset, control, formState: { errors, isSubmitting } } = useForm<PinChangeForm>({
    resolver: zodResolver(pinChangeSchema),
    defaultValues: EMPTY,
  })
  const [currentPin, newPin, confirmPin] = useWatch({ control, name: ['currentPin', 'newPin', 'confirmPin'] })
  const problem = useProblem(setError, ['currentPin', 'newPin', 'confirmPin'])

  const submit = handleSubmit(async (form) => {
    problem.clear()
    try {
      await changePin(form)
      reset(EMPTY)
      setDone(true)
    } catch (error) {
      problem.show(error)
    }
  })

  if (done) return <Page title="Change your PIN" intro="All done"><PinDone title="Your PIN is changed" text="Use the new PIN from now on. The change is recorded in your audit history." /></Page>
  if (!card) return <NoCardYet title="Change your PIN" waiting={application?.status === 'SUBMITTED' || application?.status === 'APPROVED'} />
  if (card.status !== 'ACTIVE') return <Navigate to="/card/pin-setup" replace />

  return (
    <Page title="Change your PIN" intro="You need your current PIN. Three wrong tries lock it for 15 minutes">
      <PinLayout card={card} oldPin={currentPin} oldPinName="current PIN" newPin={newPin} confirmPin={confirmPin}>
        <form onSubmit={submit} noValidate className="flex flex-col gap-5.5">
          <PinField label="Current PIN" error={errors.currentPin?.message} {...register('currentPin')} />
          <div className="grid gap-5.5 border-t border-[#d8e2ee] pt-5.5 sm:grid-cols-2">
            <PinField label="New PIN" error={errors.newPin?.message} {...register('newPin')} />
            <PinField label="Confirm new PIN" error={errors.confirmPin?.message} {...register('confirmPin')} />
          </div>
          {problem.message && <Notice kind="error">{problem.message}</Notice>}
          <Button type="submit" busy={isSubmitting} className="self-end">Change my PIN {!isSubmitting && <ArrowRight aria-hidden />}</Button>
        </form>
      </PinLayout>
    </Page>
  )
}
