import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Dashboard() {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)

  useEffect(() => {
    api
      .get('/products')
      .then(({ data }) =>
        setStats({
          products: data.length,
          low: data.filter((p) => p.lowStock).length,
          units: data.reduce((sum, p) => sum + p.quantity, 0),
          value: data.reduce((sum, p) => sum + p.quantity * Number(p.price), 0),
          mine: data.filter((p) => p.canAdjust).length,
        }),
      )
      .catch(() => setStats(null))
  }, [])

  const isAdmin = user.role === 'ADMIN'
  const isHod = user.role === 'HOD'

  return (
    <>
      <h1>Welcome, {user.fullName}</h1>
      <p className="muted">
        You are logged in as <strong>{user.username}</strong> with the role{' '}
        <span className={`badge ${user.role.toLowerCase()}`}>{user.role}</span>
        {!isAdmin && user.departmentName && (
          <>
            {' '}
            in the <strong>{user.departmentName}</strong> department
          </>
        )}
        .
      </p>

      {!isAdmin && !user.departmentName && (
        <p className="notice">
          You haven't been added to a department yet. Ask a head of department to add you to their team, and
          you'll see their products here.
        </p>
      )}

      {stats && (
        <div className="stats">
          <div className="card stat">
            <span className="stat-label">{isAdmin ? 'Products' : 'Department products'}</span>
            <span className="stat-value">{stats.products}</span>
          </div>
          <div className="card stat">
            <span className="stat-label">Units in stock</span>
            <span className="stat-value">{stats.units}</span>
          </div>
          <div className="card stat">
            <span className="stat-label">Low / out of stock</span>
            <span className={`stat-value ${stats.low > 0 ? 'warn' : ''}`}>{stats.low}</span>
          </div>
          {user.role === 'STAFF' ? (
            <div className="card stat">
              <span className="stat-label">Products you manage</span>
              <span className="stat-value">{stats.mine}</span>
            </div>
          ) : (
            <div className="card stat">
              <span className="stat-label">Stock value</span>
              <span className="stat-value">{stats.value.toFixed(2)}</span>
            </div>
          )}
        </div>
      )}

      <div className="grid">
        <div className="card">
          <h3>Products</h3>
          <p className="muted">
            {user.role === 'STAFF'
              ? 'View your department’s products and adjust stock for the ones assigned to you.'
              : 'View products and adjust stock levels.'}
          </p>
          <Link to="/products">Open products</Link>
        </div>

        {isHod && (
          <div className="card">
            <h3>My team</h3>
            <p className="muted">Add staff to your department and assign which products they manage.</p>
            <Link to="/team">Open my team</Link>
          </div>
        )}

        {(isAdmin || isHod) && (
          <div className="card">
            <h3>Reports</h3>
            <p className="muted">Stock in and out by day, week, month or year.</p>
            <Link to="/reports">Open reports</Link>
          </div>
        )}

        {isAdmin && (
          <div className="card">
            <h3>Departments</h3>
            <p className="muted">Create departments and appoint their heads.</p>
            <Link to="/departments">Open departments</Link>
          </div>
        )}

        {isAdmin && (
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
