import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowRight } from 'lucide-react'
import { useForm } from 'react-hook-form'
import { Link, useLocation } from 'react-router-dom'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { PasswordField, TextField } from '@/components/ui/field'
import { useAuth } from '@/context/AuthContext'
import { AuthLayout } from '@/features/auth/AuthLayout'
import { useProblem } from '@/hooks/useProblem'
import { loginSchema, type LoginForm } from '@/schemas/auth'

export function LoginPage() {
  const { login, expired } = useAuth()
  const { state } = useLocation()
  const { register, handleSubmit, setError, resetField, formState: { errors, isSubmitting } } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: '', password: '' },
  })
  const problem = useProblem(setError, ['email', 'password'])

  // After a successful login, GuestRoute moves the customer on to the page they wanted.
  const submit = handleSubmit(async (form) => {
    problem.clear()
    try {
      await login(form)
    } catch (error) {
      if (problem.show(error).code === 'INVALID_LOGIN') resetField('password')
    }
  })

  return (
    <AuthLayout
      title="Sign in"
      intro="Welcome back. Use your email and password."
      footer={<>New to Royal Finance? <Link to="/register" state={state} className="font-semibold text-royal hover:underline">Create an account</Link></>}
    >
      <form onSubmit={submit} noValidate className="flex flex-col gap-5.5">
        {expired && !problem.message && <Notice>You were signed out because your session ended. Please sign in again.</Notice>}
        <TextField label="Email address" type="email" autoComplete="username" placeholder="name@example.com" error={errors.email?.message} {...register('email')} />
        <PasswordField label="Password" autoComplete="current-password" placeholder="Enter your password" error={errors.password?.message} {...register('password')} />
        {problem.message && <Notice kind="error">{problem.message}</Notice>}
        <Button type="submit" size="large" busy={isSubmitting}>Sign in {!isSubmitting && <ArrowRight aria-hidden />}</Button>
      </form>
    </AuthLayout>
  )
}
