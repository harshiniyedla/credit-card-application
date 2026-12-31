import { Link } from 'react-router-dom'
import { Logo } from '@/components/shared/Logo'
import { Button } from '@/components/ui/button'

export function NotFoundPage() {
  return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-5 bg-haze px-6 text-center">
      <title>Page not found | Royal Finance</title>
      <Logo />
      <h1 className="text-5xl tracking-tight">Page not found</h1>
      <p className="max-w-100 text-lg text-[#354b63]">This address does not exist. Check it, or go back to the start.</p>
      <Button asChild><Link to="/">Go to the home page</Link></Button>
    </main>
  )
}
