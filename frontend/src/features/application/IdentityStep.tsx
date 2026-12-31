import { Notice } from '@/components/shared/Notice'
import { SelectField, TextField } from '@/components/ui/field'
import { StepFrame, useStepForm, type StepProps } from '@/features/application/StepForm'
import { DOCUMENT_NAMES } from '@/lib/format'
import { identitySchema, type IdentityInput, type IdentityValues } from '@/schemas/application'

export function IdentityStep(props: StepProps<IdentityInput, IdentityValues>) {
  const { register, submit, formState: { errors } } = useStepForm(identitySchema, props)
  return (
    <StepFrame title="Confirm who you are" intro="Choose one identity document." submit={submit} onBack={props.onBack}>
      <div className="grid gap-5.5 sm:grid-cols-2">
        <SelectField label="Document type" options={DOCUMENT_NAMES} error={errors.documentType?.message} {...register('documentType')} />
        <TextField label="Identity document ID" autoComplete="off" spellCheck={false} placeholder="6 to 20 letters and numbers" error={errors.documentNumber?.message} {...register('documentNumber')} />
      </div>
      <Notice>Remember which document you used. You need its ID again to set your PIN. Do not use a real document in this demonstration.</Notice>
    </StepFrame>
  )
}
