import { client } from '@/api/client'
import type { Card, CardDetails } from '@/types/api'

export interface PinSetup { cardNumber: string; firstTimePin: string; documentNumber: string; newPin: string; confirmPin: string }
export interface PinChange { currentPin: string; newPin: string; confirmPin: string }

export const getCard = async () => (await client.get<Card>('/cards/me')).data

/** Works only once. The server erases the number and first-time PIN afterwards. */
export const showCardDetailsOnce = async () => (await client.post<CardDetails>('/cards/me/details')).data

export const setUpPin = (form: PinSetup) => client.post('/cards/me/pin/setup', form)

export const changePin = (form: PinChange) => client.post('/cards/me/pin/change', form)
