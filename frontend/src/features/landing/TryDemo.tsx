import { Play } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { submitApplication } from '@/api/applications'
import { toProblem } from '@/api/problem'
import { Notice } from '@/components/shared/Notice'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/context/AuthContext'
import { demoAccount, demoApplication, isDemo } from '@/features/landing/demo'

/** One click: a new demo customer with a real application, opened on the dashboard. */
export function TryDemo() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [busy, setBusy] = useState(false)
  const [problem, setProblem] = useState<string | null>(null)

  async function start() {
    setBusy(true)
    setProblem(null)
    try {
      // After a failed try, the demo customer may already be logged in.
      if (!isDemo(user?.email)) await register(demoAccount())
      await submitApplication(demoApplication())
      navigate('/dashboard')
    } catch (error) {
      setProblem(toProblem(error).message)
      setBusy(false)
    }
  }

  if (user && !busy && !problem) return null
  return (
    <>
      <Button size="large" variant="outline" busy={busy} onClick={start}>{!busy && <Play aria-hidden />} {busy ? 'Preparing your demo' : 'Try demo'}</Button>
      {problem && <Notice kind="error" className="w-full">{problem}</Notice>}
    </>
  )
}
