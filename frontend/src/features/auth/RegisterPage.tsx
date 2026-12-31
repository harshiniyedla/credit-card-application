import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowRight } from 'lucide-react'
import { useForm, useWatch } from 'react-hook-form'
import { Link, useLocation } from 'react-router-dom'
import { Notice } from '@/components/shared/Notice'
import { RuleList } from '@/components/shared/RuleList'
import { Button } from '@/components/ui/button'
import { PasswordField, TextField } from '@/components/ui/field'
import { useAuth } from '@/context/AuthContext'
import { AuthLayout } from '@/features/auth/AuthLayout'
import { useProblem } from '@/hooks/useProblem'
import { passwordRules, registerSchema, type RegisterForm } from '@/schemas/auth'

export function RegisterPage() {
  const { register: createAccount } = useAuth()
  const { state } = useLocation()
  const { register, handleSubmit, setError, control, formState: { errors, isSubmitting } } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
    defaultValues: { email: '', password: '', confirmPassword: '' },
  })
  const password = useWatch({ control, name: 'password' })
  const problem = useProblem(setError, ['email', 'password'])

  // Creates the account and logs in. GuestRoute then opens the dashboard.
  const submit = handleSubmit(async ({ email, password }) => {
    problem.clear()
    try {
      await createAccount({ email, password })
    } catch (error) {
      problem.show(error)
    }
  })

  return (
    <AuthLayout
      title="Create an account"
      intro="You need an account to apply and to see your decision."
      footer={<>Already have an account? <Link to="/login" state={state} className="font-semibold text-royal hover:underline">Sign in</Link></>}
    >
      <form onSubmit={submit} noValidate className="flex flex-col gap-5">
        <TextField label="Email address" type="email" autoComplete="username" placeholder="name@example.com" error={errors.email?.message} {...register('email')} />
        <PasswordField label="Password" autoComplete="new-password" error={errors.password?.message} {...register('password')} />
        <RuleList rules={passwordRules.map(({ text, test }) => ({ text, met: test(password) }))} />
        <PasswordField label="Confirm password" autoComplete="new-password" error={errors.confirmPassword?.message} {...register('confirmPassword')} />
        {problem.message && <Notice kind="error">{problem.message}</Notice>}
        <Button type="submit" size="large" busy={isSubmitting}>Create account {!isSubmitting && <ArrowRight aria-hidden />}</Button>
      </form>
    </AuthLayout>
  )
}
