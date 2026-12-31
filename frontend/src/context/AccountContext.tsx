import { createContext, use, useCallback, useEffect, useRef, useState, type ReactNode } from 'react'
import { getApplications, getCreditScore, getProfile } from '@/api/applications'
import { getCard } from '@/api/cards'
import { toProblem } from '@/api/problem'
import type { Application, Card, CardDetails, CreditScore, Profile } from '@/types/api'

/** Everything the customer pages show. null means "does not exist yet". */
interface AccountData {
  application: Application | null
  totalApplications: number
  score: CreditScore | null
  card: Card | null
  profile: Profile | null
}

interface Account extends AccountData {
  loading: boolean
  problem: string | null
  reload: () => Promise<void>
  /** The card number and first-time PIN after they were shown. Kept in memory only, gone after a page refresh. */
  details: CardDetails | null
  setDetails: (details: CardDetails | null) => void
}

const EMPTY: AccountData = { application: null, totalApplications: 0, score: null, card: null, profile: null }
const CHECK_EVERY = 1500
const MAX_CHECKS = 80

const AccountContext = createContext<Account | null>(null)

/** Loads the customer's data once and shares it with all pages behind the login. */
export function AccountProvider({ children }: { children: ReactNode }) {
  const [data, setData] = useState(EMPTY)
  const [loading, setLoading] = useState(true)
  const [problem, setProblem] = useState<string | null>(null)
  const [details, setDetails] = useState<CardDetails | null>(null)
  const checks = useRef(0)

  const reload = useCallback(async () => {
    const [applications, score, card, profile] = await Promise.allSettled([
      getApplications(), getCreditScore(), getCard(), getProfile(),
    ])
    // If one service is down, keep what we had for that part and show the rest.
    setData((old) => ({
      application: applications.status === 'fulfilled' ? (applications.value.items[0] ?? null) : old.application,
      totalApplications: applications.status === 'fulfilled' ? applications.value.totalItems : old.totalApplications,
      score: valueOr(score, old.score),
      card: valueOr(card, old.card),
      profile: valueOr(profile, old.profile),
    }))
    const failed = [applications, score, card, profile].some((part) => part.status === 'rejected' && !isMissing(part.reason))
    setProblem(failed ? 'Some of your details could not be loaded. Please try again in a moment' : null)
    setLoading(false)
  }, [])

  useEffect(() => { void reload() }, [reload])

  // The decision and the card arrive through Kafka a moment after submitting. Ask again until they are here.
  const waiting = isWaiting(data)
  useEffect(() => {
    if (!waiting) {
      checks.current = 0
      return
    }
    if (checks.current >= MAX_CHECKS) return
    const timer = setTimeout(() => {
      checks.current++
      void reload()
    }, CHECK_EVERY)
    return () => clearTimeout(timer)
  }, [waiting, data, reload])

  return (
    <AccountContext value={{ ...data, loading, problem, reload, details, setDetails }}>{children}</AccountContext>
  )
}

function isWaiting({ application, card }: AccountData) {
  return application?.status === 'SUBMITTED' || (application?.status === 'APPROVED' && !card)
}

/** 404 is a normal answer: "you do not have this yet". */
const isMissing = (reason: unknown) => toProblem(reason).status === 404

function valueOr<T>(part: PromiseSettledResult<T>, old: T | null) {
  if (part.status === 'fulfilled') return part.value
  return isMissing(part.reason) ? null : old
}

export function useAccount() {
  const account = use(AccountContext)
  if (!account) throw new Error('useAccount needs AccountProvider')
  return account
}
