import { AxiosError } from 'axios'

/** Every failed request becomes one of these, so pages handle errors in one way. */
export class ApiProblem extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
    readonly fieldErrors: Record<string, string> = {},
  ) {
    super(message)
  }
}

export function toProblem(error: unknown): ApiProblem {
  if (error instanceof ApiProblem) return error
  if (error instanceof AxiosError) {
    const body = error.response?.data
    if (body?.code) return new ApiProblem(body.status, body.code, body.message, body.fieldErrors)
  }
  return new ApiProblem(0, 'NO_ANSWER', 'We cannot reach Royal Finance right now. Please try again in a moment')
}
