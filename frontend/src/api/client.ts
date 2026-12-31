import axios from 'axios'
import { toProblem } from '@/api/problem'

declare module 'axios' {
  interface InternalAxiosRequestConfig { alreadyRetried?: boolean }
}

/** The one place that sends requests. The browser adds the HttpOnly session cookie by itself. */
export const client = axios.create({ baseURL: '/api/v1', timeout: 15_000 })

/**
 * CSRF protection: every request that changes something carries a token that other websites cannot read.
 * It is kept in memory only, and the server gives a new one after login and logout.
 */
let csrf: { headerName: string; token: string } | null = null

export function forgetCsrfToken() {
  csrf = null
}

client.interceptors.request.use(async (config) => {
  if (config.method !== 'get') {
    csrf ??= (await client.get('/auth/csrf')).data
    config.headers.set(csrf!.headerName, csrf!.token)
  }
  return config
})

let lastAnswer = Date.now()
let onSignedOut = () => {}

/** How long ago the server last heard from us. AuthContext uses it to notice an ended session. */
export const timeSinceLastAnswer = () => Date.now() - lastAnswer

/** AuthContext listens here to learn that the session has ended. */
export function setSignedOutListener(listener: () => void) {
  onSignedOut = listener
}

client.interceptors.response.use(
  (response) => {
    lastAnswer = Date.now()
    return response
  },
  async (error) => {
    const problem = toProblem(error)
    if (problem.code === 'CSRF_TOKEN_INVALID' && !error.config.alreadyRetried) {
      forgetCsrfToken()
      return client({ ...error.config, alreadyRetried: true })
    }
    if (problem.code === 'NOT_LOGGED_IN') {
      forgetCsrfToken()
      onSignedOut()
    }
    throw problem
  },
)
