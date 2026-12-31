import { lazy, Suspense, useEffect } from 'react'
import { Route, Routes, useLocation } from 'react-router-dom'
import { LoadingScreen } from '@/components/shared/LoadingScreen'
import { LoginPage } from '@/features/auth/LoginPage'
import { RegisterPage } from '@/features/auth/RegisterPage'
import { NotFoundPage } from '@/features/errors/NotFoundPage'
import { LandingPage } from '@/features/landing/LandingPage'
import { GuestRoute, ProtectedRoute } from '@/routes/guards'

// Pages behind the login are downloaded when they are needed, so the home page opens faster.
const pages = () => import('@/routes/customerPages')
const AppShell = lazy(async () => ({ default: (await pages()).AppShell }))
const ApplicationPage = lazy(async () => ({ default: (await pages()).ApplicationPage }))
const ApplicationsPage = lazy(async () => ({ default: (await pages()).ApplicationsPage }))
const ApplyPage = lazy(async () => ({ default: (await pages()).ApplyPage }))
const CardPage = lazy(async () => ({ default: (await pages()).CardPage }))
const DashboardPage = lazy(async () => ({ default: (await pages()).DashboardPage }))
const PinChangePage = lazy(async () => ({ default: (await pages()).PinChangePage }))
const PinSetupPage = lazy(async () => ({ default: (await pages()).PinSetupPage }))
const ProfilePage = lazy(async () => ({ default: (await pages()).ProfilePage }))

/** Which page belongs to which address. */
export default function App() {
  const { pathname } = useLocation()
  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'instant' })
  }, [pathname])

  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route element={<GuestRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>
      <Route element={<ProtectedRoute />}>
        <Route element={<Suspense fallback={<LoadingScreen />}><AppShell /></Suspense>}>
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/apply" element={<ApplyPage />} />
          <Route path="/applications" element={<ApplicationsPage />} />
          <Route path="/applications/:id" element={<ApplicationPage />} />
          <Route path="/card" element={<CardPage />} />
          <Route path="/card/pin-setup" element={<PinSetupPage />} />
          <Route path="/card/pin-change" element={<PinChangePage />} />
          <Route path="/profile" element={<ProfilePage />} />
        </Route>
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
