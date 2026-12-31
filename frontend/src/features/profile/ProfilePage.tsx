import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { updateContact } from '@/api/applications'
import { EmptyState, Facts, Page, Panel } from '@/components/layout/Page'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { TextField } from '@/components/ui/field'
import { useAccount } from '@/context/AccountContext'
import { useAuth } from '@/context/AuthContext'
import { useProblem } from '@/hooks/useProblem'
import { formatDate } from '@/lib/format'
import { contactSchema, type ContactInput } from '@/schemas/application'
import type { Profile } from '@/types/api'

export function ProfilePage() {
  const { profile } = useAccount()
  const { user } = useAuth()
  return (
    <Page title="My profile" intro="Your details from the application form">
      {profile ? (
        <div className="grid items-start gap-5.5 lg:grid-cols-2">
          <Panel title="About you">
            <Facts rows={[['Full name', profile.fullName], ['Date of birth', formatDate(profile.dateOfBirth)], ['Email address', user?.email]]} />
            <p className="mt-3 text-[15px] text-muted">These prove who you are, so they cannot be changed here.</p>
          </Panel>
          <ContactForm profile={profile} />
        </div>
      ) : (
        <EmptyState title="Your profile is empty" text="We create it from your first card application." action={{ name: 'Apply for a card', to: '/apply' }} />
      )}
    </Page>
  )
}

function ContactForm({ profile }: { profile: Profile }) {
  const { reload } = useAccount()
  const [saved, setSaved] = useState(false)
  const { register, handleSubmit, setError, reset, formState: { errors, isSubmitting, isDirty } } = useForm<ContactInput>({
    resolver: zodResolver(contactSchema),
    defaultValues: { phone: profile.phone, address: profile.address },
  })
  const problem = useProblem(setError, ['phone', 'address'])

  const submit = handleSubmit(async (form) => {
    problem.clear()
    setSaved(false)
    try {
      const { phone, address } = await updateContact(form)
      reset({ phone, address })
      setSaved(true)
      await reload()
    } catch (error) {
      problem.show(error)
    }
  })

  return (
    <Panel title="How to reach you">
      <form onSubmit={submit} noValidate className="flex flex-col gap-5">
        <TextField label="Phone number" type="tel" autoComplete="tel" error={errors.phone?.message} {...register('phone')} />
        <TextField label="Address" autoComplete="street-address" error={errors.address?.message} {...register('address')} />
        {problem.message && <Notice kind="error">{problem.message}</Notice>}
        {saved && !isDirty && <Notice kind="success">Your changes are saved.</Notice>}
        <Button type="submit" busy={isSubmitting} disabled={!isDirty || isSubmitting} className="self-end">Save changes</Button>
      </form>
    </Panel>
  )
}
