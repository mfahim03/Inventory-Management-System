import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from './AuthContext.jsx'

/**
 * <ProtectedRoute />                    -> any logged-in user
 * <ProtectedRoute roles={['ADMIN']} />  -> only those roles
 */
export default function ProtectedRoute({ roles }) {
  const { user, loading } = useAuth()

  if (loading) return <p className="center-note">Loading...</p>
  if (!user) return <Navigate to="/login" replace />

  if (roles && !roles.includes(user.role)) {
    return (
      <div className="card">
        <h2>Access denied</h2>
        <p>Your role ({user.role}) can't open this page.</p>
      </div>
    )
  }

  return <Outlet />
}
