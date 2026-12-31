import { z } from 'zod'
import { hasFourDigits, isHardToGuess } from '@/lib/pinRules'
import { documentNumberSchema } from '@/schemas/application'

const pin = (empty: string) => z.string().min(1, empty).refine(hasFourDigits, 'The PIN has 4 digits')
const newPin = pin('Choose a new PIN').refine(isHardToGuess, 'This PIN is easy to guess. Avoid 1111 or 1234')
const confirmPin = z.string().min(1, 'Enter the new PIN again')

const pinsMatch = (form: { newPin: string; confirmPin: string }) => form.newPin === form.confirmPin
const mismatch = { path: ['confirmPin'], message: 'The two PINs are not the same' }

export const pinSetupSchema = z
  .object({
    cardNumber: z
      .string()
      .transform((text) => text.replace(/\s/g, ''))
      .pipe(z.string().min(1, 'Enter your card number').regex(/^\d{16}$/, 'The card number has 16 digits')),
    firstTimePin: pin('Enter your first-time PIN'),
    documentNumber: documentNumberSchema,
    newPin,
    confirmPin,
  })
  .refine(pinsMatch, mismatch)
  .refine((form) => form.newPin !== form.firstTimePin, { path: ['newPin'], message: 'Choose a PIN that is different from the first-time PIN' })

export const pinChangeSchema = z
  .object({ currentPin: pin('Enter your current PIN'), newPin, confirmPin })
  .refine(pinsMatch, mismatch)
  .refine((form) => form.newPin !== form.currentPin, { path: ['newPin'], message: 'Choose a PIN that is different from the old one' })

export type PinSetupInput = z.input<typeof pinSetupSchema>
export type PinSetupValues = z.output<typeof pinSetupSchema>
export type PinChangeForm = z.infer<typeof pinChangeSchema>
