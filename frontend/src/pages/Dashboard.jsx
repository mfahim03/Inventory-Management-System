import { Link } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Dashboard() {
  const { user } = useAuth()

  return (
    <>
      <h1>Welcome, {user.fullName}</h1>
      <p className="muted">
        You are logged in as <strong>{user.username}</strong> with the role{' '}
        <span className={`badge ${user.role.toLowerCase()}`}>{user.role}</span>.
      </p>

      <div className="grid">
        <div className="card">
          <h3>Inventory</h3>
          <p className="muted">Coming soon: products and stock levels.</p>
        </div>

        {user.role === 'ADMIN' && (
          <div className="card">
            <h3>User management</h3>
            <p className="muted">Create accounts, change roles, disable or remove users.</p>
            <Link to="/users">Open users</Link>
          </div>
        )}
      </div>
    </>
  )
}
