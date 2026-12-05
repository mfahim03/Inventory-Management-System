import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'

const emptyForm = { fullName: '', username: '', password: '', role: 'STAFF' }

export default function Users() {
  const { user: me } = useAuth()
  const [users, setUsers] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  async function load() {
    try {
      const { data } = await api.get('/users')
      setUsers(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  async function handleCreate(e) {
    e.preventDefault()
    setError('')
    try {
      await api.post('/users', form)
      setForm(emptyForm)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function handleUpdate(id, changes) {
    setError('')
    try {
      await api.put(`/users/${id}`, changes)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function handleDelete(u) {
    if (!window.confirm(`Delete ${u.username}? This cannot be undone.`)) return
    setError('')
    try {
      await api.delete(`/users/${u.id}`)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  return (
    <>
      <h1>Users</h1>
      <p className="muted">
        To make someone a Head of Department (HOD), open <strong>Departments</strong> and assign them there.
      </p>
      {error && <p className="error">{error}</p>}

      <form className="card inline-form" onSubmit={handleCreate}>
        <h3>Create user</h3>
        <div className="form-row">
          <input placeholder="Full name" value={form.fullName} onChange={update('fullName')} required />
          <input placeholder="Username" value={form.username} onChange={update('username')} required />
          <input
            type="password"
            placeholder="Password (min 6)"
            value={form.password}
            onChange={update('password')}
            required
          />
          <select value={form.role} onChange={update('role')}>
            <option value="STAFF">STAFF</option>
            <option value="ADMIN">ADMIN</option>
          </select>
          <button type="submit">Create</button>
        </div>
      </form>

      <div className="card table-wrap">
        {loading ? (
          <p>Loading...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Username</th>
                <th>Department</th>
                <th>Role</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => {
                const isMe = u.username === me.username
                return (
                  <tr key={u.id}>
                    <td>{u.fullName}</td>
                    <td>
                      {u.username} {isMe && <span className="muted">(you)</span>}
                    </td>
                    <td>{u.departmentName || <span className="muted">-</span>}</td>
                    <td>
                      <select
                        value={u.role}
                        disabled={isMe}
                        onChange={(e) => handleUpdate(u.id, { role: e.target.value })}
                      >
                        <option value="STAFF">STAFF</option>
                        <option value="ADMIN">ADMIN</option>
                        {u.role === 'HOD' && (
                          <option value="HOD" disabled>
                            HOD
                          </option>
                        )}
                      </select>
                    </td>
                    <td>{u.enabled ? 'Active' : 'Disabled'}</td>
                    <td className="actions">
                      <button disabled={isMe} onClick={() => handleUpdate(u.id, { enabled: !u.enabled })}>
                        {u.enabled ? 'Disable' : 'Enable'}
                      </button>
                      <button className="danger" disabled={isMe} onClick={() => handleDelete(u)}>
                        Delete
                      </button>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
