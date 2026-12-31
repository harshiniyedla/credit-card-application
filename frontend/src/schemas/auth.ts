import { z } from 'zod'

const email = z.string().trim().min(1, 'Enter your email address').max(254, 'Email address is too long')

export const loginSchema = z.object({
  email,
  password: z.string().min(1, 'Enter your password'),
})

/** The rules shown under the password field. The server checks them again. */
export const passwordRules = [
  { text: 'At least 8 characters', test: (password: string) => password.length >= 8 },
  { text: 'At least one letter', test: (password: string) => /[A-Za-z]/.test(password) },
  { text: 'At least one number', test: (password: string) => /\d/.test(password) },
]

export const registerSchema = z
  .object({
    email: email.pipe(z.email('Enter a valid email address, such as maya@example.com')),
    password: z
      .string()
      .min(1, 'Enter a password')
      .max(72, 'Use at most 72 characters')
      .regex(/^[\x20-\x7E]*$/, 'Use English letters, numbers and symbols only')
      .refine((password) => passwordRules.every((rule) => rule.test(password)), 'Follow the three rules below'),
    confirmPassword: z.string().min(1, 'Enter the password again'),
  })
  .refine((form) => form.password === form.confirmPassword, {
    path: ['confirmPassword'],
    message: 'The two passwords are not the same',
  })

export type LoginForm = z.infer<typeof loginSchema>
export type RegisterForm = z.infer<typeof registerSchema>
