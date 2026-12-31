import { useState } from 'react'
import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { toProblem } from '@/api/problem'

/**
 * Shows server errors in a form: beside the field when the server names one,
 * otherwise in a message box above the button.
 */
export function useProblem<T extends FieldValues>(setError: UseFormSetError<T>, fields: readonly Path<T>[]) {
  const [message, setMessage] = useState<string | null>(null)

  function show(error: unknown) {
    const problem = toProblem(error)
    const known = fields.filter((field) => problem.fieldErrors[field])
    known.forEach((field, i) => setError(field, { message: problem.fieldErrors[field] }, { shouldFocus: i === 0 }))
    setMessage(known.length > 0 ? null : problem.message)
    return problem
  }

  return { message, show, clear: () => setMessage(null) }
}
