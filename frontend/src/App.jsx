import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './auth/ProtectedRoute.jsx'
import Layout from './components/Layout.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Dashboard from './pages/Dashboard.jsx'
import Products from './pages/Products.jsx'
import Users from './pages/Users.jsx'
import Departments from './pages/Departments.jsx'
import Team from './pages/Team.jsx'
import Reports from './pages/Reports.jsx'

export default function App() {
  return (
    <Routes>
      {/* Public */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Any logged-in user */}
      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/" element={<Dashboard />} />
          <Route path="/products" element={<Products />} />

          {/* Admin only */}
          <Route element={<ProtectedRoute roles={['ADMIN']} />}>
            <Route path="/users" element={<Users />} />
            <Route path="/departments" element={<Departments />} />
          </Route>

          {/* Head of Department only */}
          <Route element={<ProtectedRoute roles={['HOD']} />}>
            <Route path="/team" element={<Team />} />
          </Route>

          {/* Admin and Head of Department */}
          <Route element={<ProtectedRoute roles={['ADMIN', 'HOD']} />}>
            <Route path="/reports" element={<Reports />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
