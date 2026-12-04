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
        }),
      )
      .catch(() => setStats(null))
  }, [])

  return (
    <>
      <h1>Welcome, {user.fullName}</h1>
      <p className="muted">
        You are logged in as <strong>{user.username}</strong> with the role{' '}
        <span className={`badge ${user.role.toLowerCase()}`}>{user.role}</span>.
      </p>

      {stats && (
        <div className="stats">
          <div className="card stat">
            <span className="stat-label">Products</span>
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
          <div className="card stat">
            <span className="stat-label">Stock value</span>
            <span className="stat-value">{stats.value.toFixed(2)}</span>
          </div>
        </div>
      )}

      <div className="grid">
        <div className="card">
          <h3>Products</h3>
          <p className="muted">View products and adjust stock levels.</p>
          <Link to="/products">Open products</Link>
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
