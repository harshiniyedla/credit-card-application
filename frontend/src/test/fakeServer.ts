import { AxiosError, type InternalAxiosRequestConfig } from 'axios'
import { client, forgetCsrfToken } from '@/api/client'

type Answer = { status: number; body?: unknown }
export interface SentRequest { method: string; url: string; body: unknown; csrf: unknown }

/** Stands in for the gateway. Keys look like "POST /auth/login". Returns every request that was sent. */
export function fakeServer(answers: Record<string, Answer | ((request: SentRequest) => Answer)>) {
  const sent: SentRequest[] = []
  forgetCsrfToken()
  client.defaults.adapter = async (config: InternalAxiosRequestConfig) => {
    const request = {
      method: config.method!.toUpperCase(), url: config.url!,
      body: config.data ? JSON.parse(config.data) : undefined, csrf: config.headers.get('X-CSRF-TOKEN'),
    }
    sent.push(request)
    const answer = answers[`${request.method} ${request.url}`] ?? (request.url === '/auth/csrf' ? { status: 200, body: { headerName: 'X-CSRF-TOKEN', token: 'token-1' } } : problem(404, 'NOT_FOUND', 'Not found'))
    const { status, body } = typeof answer === 'function' ? answer(request) : answer
    const response = { status, data: body, statusText: '', headers: {}, config }
    if (status >= 400) throw new AxiosError('failed', undefined, config, null, response)
    return response
  }
  return sent
}

export const problem = (status: number, code: string, message: string, fieldErrors = {}): Answer =>
  ({ status, body: { status, code, message, fieldErrors } })

export const signedOut = problem(401, 'NOT_LOGGED_IN', 'Please log in')
