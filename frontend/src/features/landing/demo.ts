import type { Credentials } from '@/api/auth'
import type { ApplicationRequest } from '@/types/api'

/** ".example" is reserved for examples, so no real person can have such an address. */
const DEMO_EMAIL = '@demo.example'
export const DEMO_DOCUMENT = 'DEMO12345'

export const isDemo = (email?: string) => Boolean(email?.endsWith(DEMO_EMAIL))

/** Every visitor gets a new account. The random password is used once and never kept. */
export const demoAccount = (): Credentials => ({
  email: crypto.randomUUID() + DEMO_EMAIL,
  password: `Demo1-${crypto.randomUUID()}`,
})

/** Made-up answers that lead to a Platinum card. Phone numbers must differ, and area code 555 is not in use. */
export const demoApplication = (): ApplicationRequest => ({
  fullName: 'Alex Demo',
  phone: `+1555${String(crypto.getRandomValues(new Uint32Array(1))[0] % 10_000_000).padStart(7, '0')}`,
  dateOfBirth: '1994-05-12',
  address: '12 Sample Street',
  employmentType: 'SALARIED',
  employerName: 'Example Corp',
  annualSalary: 240_000,
  existingCardCount: 0,
  documentType: 'PASSPORT',
  documentNumber: DEMO_DOCUMENT,
})
