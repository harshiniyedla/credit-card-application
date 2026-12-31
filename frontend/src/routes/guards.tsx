import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { LoadingScreen } from '@/components/shared/LoadingScreen'
import { useAuth } from '@/context/AuthContext'

/** Pages behind the login. After login, the customer returns to the page they wanted. */
export function ProtectedRoute() {
  const { user, loading } = useAuth()
  const location = useLocation()
  if (loading) return <LoadingScreen />
  return user ? <Outlet /> : <Navigate to="/login" replace state={{ from: location.pathname }} />
}

/** Login and register make no sense for someone who is already logged in. */
export function GuestRoute() {
  const { user, loading } = useAuth()
  const from = useLocation().state?.from
  if (loading) return <LoadingScreen />
  return user ? <Navigate to={from ?? '/dashboard'} replace /> : <Outlet />
}
