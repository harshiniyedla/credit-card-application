/** The shapes the backend sends. They match the Java records in each service. */

export interface User { id: number; email: string }

export type ApplicationStatus = 'SUBMITTED' | 'APPROVED' | 'DOCUMENTS_REQUIRED'
export type EmploymentType = 'SALARIED' | 'SELF_EMPLOYED' | 'RETIRED'
export type DocumentType = 'PASSPORT' | 'DRIVING_LICENCE' | 'NATIONAL_ID'
export type CardType = 'PLATINUM' | 'GOLD' | 'VISA'

export interface ApplicationRequest {
  fullName: string
  phone: string
  dateOfBirth: string
  address: string
  employmentType: EmploymentType
  employerName: string
  annualSalary: number
  existingCardCount: number
  documentType: DocumentType
  documentNumber: string
}

export interface Application {
  id: number
  referenceNo: string
  status: ApplicationStatus
  employmentType: EmploymentType
  employerName: string | null
  annualSalary: number
  existingCardCount: number
  documentType: DocumentType
  documentLast4: string
  submittedAt: string
  // Empty until the decision is made
  creditScore: number | null
  cardType: CardType | null
  creditLimit: number | null
  decisionReason: string | null
  decidedAt: string | null
}

export interface Page<T> { items: T[]; page: number; size: number; totalItems: number; totalPages: number }

export interface CreditScore { score: number; reason: string; calculatedAt: string }

export interface Card {
  cardType: CardType
  maskedNumber: string
  creditLimit: number
  expiryDate: string
  status: 'PENDING_PIN' | 'ACTIVE'
  /** The full number and first-time PIN can still be shown once. */
  detailsAvailable: boolean
}

export interface CardDetails { cardNumber: string; firstTimePin: string }

export interface Profile { id: number; fullName: string; phone: string; dateOfBirth: string; address: string }
