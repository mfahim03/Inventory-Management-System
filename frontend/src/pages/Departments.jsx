import { useEffect, useState } from 'react'
import api, { getErrorMessage } from '../api/axios'

const emptyForm = { name: '', description: '' }

export default function Departments() {
  const [departments, setDepartments] = useState([])
  const [users, setUsers] = useState([])
  const [heads, setHeads] = useState({}) // departmentId -> selected user id ('' = no head)
  const [form, setForm] = useState(emptyForm)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  async function load() {
    try {
      const [d, u] = await Promise.all([api.get('/departments'), api.get('/users')])
      setDepartments(d.data)
      setUsers(u.data)
      setHeads({})
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function handleCreate(e) {
    e.preventDefault()
    setError('')
    try {
      await api.post('/departments', form)
      setForm(emptyForm)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function handleSaveHead(department) {
    setError('')
    const value = heads[department.id] ?? String(department.head?.id ?? '')
    try {
      await api.put(`/departments/${department.id}/head`, { userId: value === '' ? null : Number(value) })
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  // Who can be offered as head of this department: not an admin, enabled, and not already head elsewhere.
  function candidatesFor(department) {
    return users.filter((u) => {
      if (u.role === 'ADMIN' || !u.enabled) return false
      if (u.role === 'HOD' && u.departmentId !== department.id) return false
      return true
    })
  }

  return (
    <>
      <h1>Departments</h1>
      <p className="muted">
        Appoint a head of department (HOD) for each department. Heads then build their own team and decide who
        manages which products.
      </p>
      {error && <p className="error">{error}</p>}

      <form className="card inline-form" onSubmit={handleCreate}>
        <h3>Add department</h3>
        <div className="form-row">
          <input
            placeholder="Department name"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
          <input
            placeholder="Description (optional)"
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
          <button type="submit">Add</button>
        </div>
      </form>

      <div className="card table-wrap">
        {loading ? (
          <p>Loading...</p>
        ) : departments.length === 0 ? (
          <p className="muted">No departments yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Department</th>
                <th>Members</th>
                <th>Products</th>
                <th>Head of department</th>
              </tr>
            </thead>
            <tbody>
              {departments.map((d) => {
                const selected = heads[d.id] ?? String(d.head?.id ?? '')
                const changed = selected !== String(d.head?.id ?? '')
                return (
                  <tr key={d.id}>
                    <td>
                      <strong>{d.name}</strong>
                      {d.description && <div className="muted small">{d.description}</div>}
                    </td>
                    <td>{d.memberCount}</td>
                    <td>{d.productCount}</td>
                    <td>
                      <div className="head-picker">
                        <select
                          value={selected}
                          onChange={(e) => setHeads({ ...heads, [d.id]: e.target.value })}
                        >
                          <option value="">No head assigned</option>
                          {candidatesFor(d).map((u) => (
                            <option key={u.id} value={u.id}>
                              {u.fullName} (@{u.username}) - {u.departmentName || 'no department'}
                            </option>
                          ))}
                        </select>
                        <button disabled={!changed} onClick={() => handleSaveHead(d)}>
                          Save
                        </button>
                      </div>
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
