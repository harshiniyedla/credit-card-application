export const hasFourDigits = (pin: string) => /^\d{4}$/.test(pin)

/** Refuses 1111, 1234 and 4321. The server checks the same rules again. */
export const isHardToGuess = (pin: string) =>
  hasFourDigits(pin) && new Set(pin).size > 1 && !'0123456789'.includes(pin) && !'9876543210'.includes(pin)
