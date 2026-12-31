import type { ApplicationStatus, CardType, DocumentType, EmploymentType } from '@/types/api'

const dollars = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 2, trailingZeroDisplay: 'stripIfInteger' })
const time = new Intl.DateTimeFormat('en-GB', { hour: '2-digit', minute: '2-digit' })
const day = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'long', year: 'numeric' })

export const formatMoney = (amount: number) => dollars.format(amount)

/** "Today at 10:39" or "31 December 2026 at 10:39" */
export function formatMoment(iso: string) {
  const moment = new Date(iso)
  const isToday = moment.toDateString() === new Date().toDateString()
  return `${isToday ? 'Today' : day.format(moment)} at ${time.format(moment)}`
}

export const formatTime = (iso: string) => time.format(new Date(iso))

/** A date without a time, such as a birthday. T00:00 keeps it on the same day in every time zone. */
export const formatDate = (isoDate: string) => day.format(new Date(`${isoDate}T00:00`))

/** 2031-12-31 becomes 12/31, as printed on a card. */
export const formatExpiry = (isoDate: string) => `${isoDate.slice(5, 7)}/${isoDate.slice(2, 4)}`

/** 9999123412341234 becomes 9999 1234 1234 1234. */
export const formatCardNumber = (text: string) =>
  text.replace(/\D/g, '').slice(0, 16).replace(/(.{4})(?=.)/g, '$1 ')

/** 240000 becomes 240,000 while typing. Two decimals are allowed. */
export function formatSalary(text: string) {
  const [whole, decimals] = text.replace(/[^\d.]/g, '').split('.')
  const digits = whole.replace(/^0+(?=\d)/, '').slice(0, 9).replace(/\B(?=(\d{3})+$)/g, ',')
  return decimals === undefined ? digits : `${digits}.${decimals.slice(0, 2)}`
}

export const CARD_NAMES: Record<CardType, string> = { PLATINUM: 'Platinum', GOLD: 'Gold', VISA: 'Visa' }
export const STATUS_NAMES: Record<ApplicationStatus, string> = {
  SUBMITTED: 'In review', APPROVED: 'Approved', DOCUMENTS_REQUIRED: 'Documents needed',
}
export const EMPLOYMENT_NAMES: Record<EmploymentType, string> = {
  SALARIED: 'Salaried', SELF_EMPLOYED: 'Self-employed', RETIRED: 'Retired',
}
export const DOCUMENT_NAMES: Record<DocumentType, string> = {
  PASSPORT: 'Passport', DRIVING_LICENCE: 'Driving licence', NATIONAL_ID: 'National ID card',
}
