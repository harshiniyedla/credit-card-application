import { TextField } from '@/components/ui/field'
import { StepFrame, useStepForm, type StepProps } from '@/features/application/StepForm'
import { latestBirthday, personalSchema, type PersonalInput, type PersonalValues } from '@/schemas/application'

export function PersonalStep(props: StepProps<PersonalInput, PersonalValues>) {
  const { register, submit, formState: { errors } } = useStepForm(personalSchema, props)
  return (
    <StepFrame title="Tell us about you" intro="Use the same name as on your identity document." submit={submit}>
      <TextField label="Full name" autoComplete="name" error={errors.fullName?.message} {...register('fullName')} />
      <div className="grid gap-5.5 sm:grid-cols-2">
        <TextField label="Phone number" type="tel" autoComplete="tel" placeholder="+1 202 555 0142" error={errors.phone?.message} {...register('phone')} />
        <TextField label="Date of birth" type="date" autoComplete="bday" min="1900-01-01" max={latestBirthday()} error={errors.dateOfBirth?.message} {...register('dateOfBirth')} />
      </div>
      <TextField label="Address" autoComplete="street-address" error={errors.address?.message} {...register('address')} />
    </StepFrame>
  )
}
