import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <>
      <nav className="navbar">
        <strong>Inventory</strong>
        <div className="nav-links">
          <Link to="/">Dashboard</Link>
          <Link to="/products">Products</Link>
          {user.role === 'ADMIN' && <Link to="/users">Users</Link>}
        </div>
        <div className="nav-user">
          <span>
            {user.fullName} <span className={`badge ${user.role.toLowerCase()}`}>{user.role}</span>
          </span>
          <button onClick={handleLogout}>Log out</button>
        </div>
      </nav>
      <main className="container">
        <Outlet />
      </main>
    </>
  )
}
