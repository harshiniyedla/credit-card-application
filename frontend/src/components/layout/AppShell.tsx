import { CreditCard, FileText, House, LockKeyhole, LogOut, Menu, Plus, UserRound, X, type LucideIcon } from 'lucide-react'
import { useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router-dom'
import { Logo } from '@/components/shared/Logo'
import { LoadingScreen } from '@/components/shared/LoadingScreen'
import { Notice } from '@/components/shared/Notice'
import { AccountProvider, useAccount } from '@/context/AccountContext'
import { useAuth } from '@/context/AuthContext'
import { DEMO_DOCUMENT, isDemo } from '@/features/landing/demo'
import { cn } from '@/lib/utils'

/** The frame around all customer pages: menu on the left, page on the right. */
export function AppShell() {
  return (
    <AccountProvider>
      <Frame />
    </AccountProvider>
  )
}

function Frame() {
  const { loading, problem } = useAccount()
  const { user } = useAuth()
  return (
    <div className="flex min-h-dvh flex-col bg-page lg:flex-row">
      <Sidebar />
      <main className="min-w-0 flex-1 bg-haze-page px-4 pt-6 pb-9 sm:px-8">
        <div className="mx-auto flex max-w-290 flex-col gap-5.5">
          {isDemo(user?.email) && <Notice>Demo account with made-up details. To set your PIN, use document ID <strong>{DEMO_DOCUMENT}</strong>. After you sign out, you cannot open this account again.</Notice>}
          {problem && <Notice kind="error">{problem}</Notice>}
          {loading ? <LoadingScreen /> : <Outlet />}
        </div>
      </main>
    </div>
  )
}

function Sidebar() {
  const [open, setOpen] = useState(false)
  const { card } = useAccount()
  const links: [LucideIcon, string, string][] = [
    [House, 'Dashboard', '/dashboard'],
    [Plus, 'Apply for a card', '/apply'],
    [FileText, 'My applications', '/applications'],
    [CreditCard, 'My card', '/card'],
    [LockKeyhole, 'PIN and security', card?.status === 'ACTIVE' ? '/card/pin-change' : '/card/pin-setup'],
    [UserRound, 'My profile', '/profile'],
  ]
  return (
    <div className="flex shrink-0 flex-col gap-7 bg-navy px-4 py-4 text-white lg:sticky lg:top-0 lg:h-dvh lg:w-61 lg:overflow-y-auto lg:pt-7 lg:pb-5">
      <div className="flex items-center justify-between lg:px-2.5">
        <Link to="/" aria-label="Royal Finance, home page" className="rounded-lg"><Logo dark /></Link>
        <button type="button" aria-expanded={open} aria-controls="menu" onClick={() => setOpen(!open)} className="grid size-11 place-items-center rounded-lg hover:bg-white/10 lg:hidden">
          {open ? <X aria-hidden /> : <Menu aria-hidden />}
          <span className="sr-only">Menu</span>
        </button>
      </div>
      <div id="menu" className={cn('flex-1 flex-col justify-between gap-7 lg:flex', open ? 'flex' : 'hidden')}>
        <nav aria-label="Main" className="flex flex-col gap-1">
          {links.map(([Icon, name, to]) => (
            <NavLink key={name} to={to} end={to === '/card'} onClick={() => setOpen(false)}
              className={({ isActive }) => cn('flex min-h-11.5 items-center gap-3 rounded-xl px-3.5', isActive ? 'bg-white font-bold text-navy' : 'font-medium text-[#d3e2f0] hover:bg-white/10 hover:text-white')}>
              <Icon className="size-5" aria-hidden />{name}
            </NavLink>
          ))}
        </nav>
        <Person />
      </div>
    </div>
  )
}

function Person() {
  const { user, logout } = useAuth()
  const { profile } = useAccount()
  const [problem, setProblem] = useState(false)
  const name = profile?.fullName ?? user?.email ?? ''
  const initials = name.split(' ').map((word) => word[0]).join('').slice(0, 2).toUpperCase()
  return (
    <div className="flex flex-col gap-2 rounded-2xl bg-navy-deep p-3">
      <div className="flex items-center gap-3">
        <span className="grid size-10 shrink-0 place-items-center rounded-full bg-teal font-bold" aria-hidden>{initials}</span>
        <div className="min-w-0 leading-snug">
          <div className="truncate font-semibold" title={name}>{name}</div>
          <div className="text-sm text-[#bcd0e2]">Customer</div>
        </div>
      </div>
      <button type="button" onClick={() => logout().catch(() => setProblem(true))} className="flex min-h-11 items-center justify-center gap-2 rounded-lg font-semibold text-[#d3e2f0] hover:bg-white/10 hover:text-white">
        <LogOut className="size-4.5" aria-hidden /> Sign out
      </button>
      {problem && <p role="alert" className="text-center text-sm text-[#ffc9cf]">Could not sign out. Please try again.</p>}
    </div>
  )
}
