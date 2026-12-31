import type { ReactNode } from 'react'
import { BankCard } from '@/components/shared/BankCard'
import { RuleList } from '@/components/shared/RuleList'
import { useAccount } from '@/context/AccountContext'
import { formatExpiry } from '@/lib/format'
import { hasFourDigits, isHardToGuess } from '@/lib/pinRules'
import type { Card } from '@/types/api'

interface Props { card: Card; children: ReactNode; oldPin: string; oldPinName: string; newPin: string; confirmPin: string }

/** The form on the left. The card and the live PIN rules on the right. */
export function PinLayout({ card, children, oldPin, oldPinName, newPin, confirmPin }: Props) {
  const { profile } = useAccount()
  return (
    <div className="grid items-start gap-5.5 xl:grid-cols-[1.35fr_1fr]">
      <section className="panel p-6 sm:p-8">{children}</section>
      <section className="flex flex-col gap-8 rounded-2xl border border-line bg-haze p-6 sm:p-8">
        <div className="mx-auto w-full max-w-88 perspective-[1200px]">
          <div className="transform-[rotateX(8deg)_rotateY(-12deg)_rotateZ(2deg)]">
            <BankCard type={card.cardType} name={profile?.fullName} number={`•••• •••• •••• ${card.maskedNumber.slice(-4)}`} expiry={formatExpiry(card.expiryDate)} />
          </div>
        </div>
        <div>
          <h2 className="mb-3 text-lg">Your PIN must</h2>
          <RuleList rules={[
            { text: 'Have four digits', met: hasFourDigits(newPin) },
            { text: 'Avoid repeats and runs, such as 1111 or 1234', met: isHardToGuess(newPin) },
            { text: `Be different from your ${oldPinName}`, met: hasFourDigits(newPin) && hasFourDigits(oldPin) && newPin !== oldPin },
            { text: 'Match in both boxes', met: hasFourDigits(newPin) && newPin === confirmPin },
          ]} />
        </div>
      </section>
    </div>
  )
}
