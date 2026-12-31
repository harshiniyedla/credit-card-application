import { createContext, use, useCallback, useEffect, useState, type ReactNode } from 'react'
import * as authApi from '@/api/auth'
import { setSignedOutListener, timeSinceLastAnswer } from '@/api/client'
import type { User } from '@/types/api'

const SESSION_TIME = 15 * 60_000

interface Auth {
  user: User | null
  /** true while we ask the server who is logged in */
  loading: boolean
  /** true when the session ended by itself, so the login page can explain it */
  expired: boolean
  login: (credentials: authApi.Credentials) => Promise<void>
  register: (credentials: authApi.Credentials) => Promise<void>
  logout: () => Promise<void>
}

const AuthContext = createContext<Auth | null>(null)

/** Knows who is logged in. The server decides this. The browser only asks. */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const [expired, setExpired] = useState(false)

  useEffect(() => {
    authApi.getCurrentUser().then(setUser, () => setUser(null)).finally(() => setLoading(false))
  }, [])

  // While someone is logged in: react when the server says the session has ended,
  // and ask it after 15 quiet minutes so private details do not stay on the screen.
  useEffect(() => {
    if (!user) return
    setSignedOutListener(() => {
      setUser(null)
      setExpired(true)
    })
    const timer = setInterval(() => {
      if (timeSinceLastAnswer() > SESSION_TIME) authApi.getCurrentUser().catch(() => {})
    }, 20_000)
    return () => {
      setSignedOutListener(() => {})
      clearInterval(timer)
    }
  }, [user])

  const login = useCallback(async (credentials: authApi.Credentials) => {
    const loggedIn = await authApi.login(credentials)
    setExpired(false)
    setUser(loggedIn)
  }, [])

  const register = useCallback(async (credentials: authApi.Credentials) => {
    await authApi.register(credentials)
    await login(credentials)
  }, [login])

  const logout = useCallback(async () => {
    await authApi.logout()
    setExpired(false)
    setUser(null)
  }, [])

  return <AuthContext value={{ user, loading, expired, login, register, logout }}>{children}</AuthContext>
}

export function useAuth() {
  const auth = use(AuthContext)
  if (!auth) throw new Error('useAuth needs AuthProvider')
  return auth
}
