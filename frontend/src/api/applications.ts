import { client } from '@/api/client'
import type { Application, ApplicationRequest, CreditScore, Page, Profile } from '@/types/api'

export const submitApplication = async (form: ApplicationRequest) =>
  (await client.post<Application>('/applications', form)).data

export const getApplications = async (page = 0) =>
  (await client.get<Page<Application>>('/applications', { params: { page, size: 10 } })).data

export const getApplication = async (id: string) =>
  (await client.get<Application>(`/applications/${encodeURIComponent(id)}`)).data

export const getCreditScore = async () => (await client.get<CreditScore>('/credit-score')).data

export const getProfile = async () => (await client.get<Profile>('/customers/me')).data

export const updateContact = async (contact: { phone: string; address: string }) =>
  (await client.put<Profile>('/customers/me', contact)).data
