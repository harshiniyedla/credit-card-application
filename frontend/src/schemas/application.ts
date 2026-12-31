import { z } from 'zod'

/** One schema for each step of the form. The backend checks everything again. */

export const contactSchema = z.object({
  phone: z
    .string()
    .transform((text) => text.replace(/[\s().-]/g, ''))
    .pipe(z.string().min(1, 'Enter your phone number').regex(/^\+[1-9]\d{7,14}$/, 'Start with the country code, such as +12025550142')),
  address: z.string().trim().min(1, 'Enter your address').max(300, 'Address is too long'),
})

export const personalSchema = contactSchema.extend({
  fullName: z.string().trim().min(1, 'Enter your full name').max(120, 'Name is too long'),
  dateOfBirth: z
    .string()
    .min(1, 'Enter your date of birth')
    .refine((date) => date <= latestBirthday(), 'You must be at least 18 years old'),
})

export const workSchema = z
  .object({
    employmentType: z.enum(['SALARIED', 'SELF_EMPLOYED', 'RETIRED']),
    employerName: z.string().trim().max(120, 'Employer name is too long'),
    annualSalary: z
      .string()
      .min(1, 'Enter your annual salary')
      .transform((text) => Number(text.replaceAll(',', '')))
      .pipe(z.number('Enter the salary in numbers').min(0).max(999_999_999.99, 'Salary is too high')),
    existingCardCount: z.number().int().min(0).max(99),
  })
  .refine((form) => form.employmentType !== 'SALARIED' || Boolean(form.employerName?.trim()), {
    path: ['employerName'],
    message: 'Enter your employer name',
    // Check this even while other fields still have mistakes, so all messages appear together.
    when: () => true,
  })

export const documentNumberSchema = z
  .string()
  .transform((text) => text.replace(/[\s-]/g, '').toUpperCase())
  .pipe(z.string().min(1, 'Enter your document number').regex(/^[A-Z0-9]{6,20}$/, 'Use 6 to 20 letters and numbers'))

export const identitySchema = z.object({
  documentType: z.enum(['PASSPORT', 'DRIVING_LICENCE', 'NATIONAL_ID']),
  documentNumber: documentNumberSchema,
})

/** Input = what is typed. Output = the clean value that is sent. */
export type ContactInput = z.input<typeof contactSchema>
export type PersonalInput = z.input<typeof personalSchema>
export type PersonalValues = z.output<typeof personalSchema>
export type WorkInput = z.input<typeof workSchema>
export type WorkValues = z.output<typeof workSchema>
export type IdentityInput = z.input<typeof identitySchema>
export type IdentityValues = z.output<typeof identitySchema>

/** Someone born on this day turns 18 today. Written as 2008-12-31, so dates can be compared as text. */
export function latestBirthday(today = new Date()) {
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  return `${today.getFullYear() - 18}-${month}-${day}`
}
