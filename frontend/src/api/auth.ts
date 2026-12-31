import { client, forgetCsrfToken } from '@/api/client'
import type { User } from '@/types/api'

export interface Credentials { email: string; password: string }

export const getCurrentUser = async () => (await client.get<User>('/auth/me')).data

export async function login(credentials: Credentials) {
  const user = (await client.post<User>('/auth/login', credentials)).data
  forgetCsrfToken()
  return user
}

export const register = async (credentials: Credentials) =>
  (await client.post<User>('/auth/register', credentials)).data

export async function logout() {
  await client.post('/auth/logout')
  forgetCsrfToken()
}
