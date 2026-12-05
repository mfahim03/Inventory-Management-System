import { useEffect, useMemo, useState } from 'react'
import api, { getErrorMessage } from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'

export default function Team() {
  const { user } = useAuth()
  const [team, setTeam] = useState(null)
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [addId, setAddId] = useState('')

  // Product-assignment editor
  const [editing, setEditing] = useState(null) // the staff member being edited
  const [selected, setSelected] = useState(new Set())
  const [filter, setFilter] = useState('')
  const [saving, setSaving] = useState(false)

  async function load() {
    try {
      const [t, p] = await Promise.all([api.get('/team'), api.get('/products')])
      setTeam(t.data)
      setProducts(p.data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function handleAdd(e) {
    e.preventDefault()
    if (!addId) return
    setError('')
    try {
      const { data } = await api.post('/team/members', { userId: Number(addId) })
      setTeam(data)
      setAddId('')
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function handleRemove(member) {
    if (!window.confirm(`Remove ${member.fullName} from your team? Their product responsibilities will be cleared.`)) return
    setError('')
    try {
      const { data } = await api.delete(`/team/members/${member.id}`)
      setTeam(data)
      if (editing?.id === member.id) setEditing(null)
      await refreshProducts()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function refreshProducts() {
    try {
      const { data } = await api.get('/products')
      setProducts(data)
    } catch {
      /* ignore */
    }
  }

  function openEditor(member) {
    setEditing(member)
    setSelected(new Set(member.products.map((p) => p.id)))
    setFilter('')
  }

  function toggle(id) {
    const next = new Set(selected)
    if (next.has(id)) next.delete(id)
    else next.add(id)
    setSelected(next)
  }

  const shown = useMemo(() => {
    const q = filter.trim().toLowerCase()
    return products.filter((p) => !q || p.name.toLowerCase().includes(q) || p.sku.toLowerCase().includes(q))
  }, [products, filter])

  function selectShown(value) {
    const next = new Set(selected)
    shown.forEach((p) => (value ? next.add(p.id) : next.delete(p.id)))
    setSelected(next)
  }

  async function handleSave() {
    setSaving(true)
    setError('')
    try {
      const { data } = await api.put(`/team/members/${editing.id}/products`, { productIds: [...selected] })
      setTeam(data)
      setEditing(null)
      await refreshProducts()
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <p>Loading...</p>
  if (!team) return <p className="error">{error || 'Could not load your team.'}</p>

  return (
    <>
      <h1>My Team</h1>
      <p className="muted">
        You are the head of the <strong>{team.department.name}</strong> department. Add staff to your team, then
        choose which products each person is responsible for. Staff can only adjust stock for the products you
        assign to them.
      </p>
      {error && <p className="error">{error}</p>}

      <form className="card inline-form" onSubmit={handleAdd}>
        <h3>Add staff to your department</h3>
        {team.unassignedStaff.length === 0 ? (
          <p className="muted">
            No unassigned staff available. New people appear here after they register (or an admin creates their
            account) and aren't in any department yet.
          </p>
        ) : (
          <div className="form-row">
            <select value={addId} onChange={(e) => setAddId(e.target.value)}>
              <option value="">Choose a person...</option>
              {team.unassignedStaff.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.fullName} (@{s.username})
                </option>
              ))}
            </select>
            <button type="submit" disabled={!addId}>
              Add to team
            </button>
          </div>
        )}
      </form>

      {editing && (
        <div className="card">
          <h3>Products managed by {editing.fullName}</h3>
          {products.length === 0 ? (
            <p className="muted">
              Your department has no products yet. Ask an admin to assign products to {team.department.name}.
            </p>
          ) : (
            <>
              <div className="toolbar">
                <input
                  className="search"
                  placeholder="Search products"
                  value={filter}
                  onChange={(e) => setFilter(e.target.value)}
                />
                <button className="secondary" onClick={() => selectShown(true)}>
                  Select shown
                </button>
                <button className="secondary" onClick={() => selectShown(false)}>
                  Clear shown
                </button>
              </div>
              <div className="checklist">
                {shown.map((p) => (
                  <label key={p.id} className="check-row">
                    <input type="checkbox" checked={selected.has(p.id)} onChange={() => toggle(p.id)} />
                    <span>
                      {p.name} <span className="muted small">({p.sku})</span>
                    </span>
                  </label>
                ))}
              </div>
              <p className="muted small">{selected.size} selected</p>
            </>
          )}
          <div className="form-actions">
            <button onClick={handleSave} disabled={saving}>
              {saving ? 'Saving...' : 'Save responsibilities'}
            </button>
            <button className="secondary" onClick={() => setEditing(null)}>
              Cancel
            </button>
          </div>
        </div>
      )}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Role</th>
              <th>Responsible for</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {team.members.map((m) => {
              const isMe = m.id === user.id
              return (
                <tr key={m.id}>
                  <td>
                    {m.fullName} <span className="muted small">@{m.username}</span>
                  </td>
                  <td>
                    <span className={`badge ${m.role.toLowerCase()}`}>{m.role}</span>
                  </td>
                  <td>
                    {isMe ? (
                      <span className="muted small">All products in your department</span>
                    ) : m.products.length === 0 ? (
                      <span className="muted">Nothing assigned yet</span>
                    ) : (
                      <div className="chips">
                        {m.products.slice(0, 4).map((p) => (
                          <span key={p.id} className="chip">
                            {p.name}
                          </span>
                        ))}
                        {m.products.length > 4 && <span className="muted small">+{m.products.length - 4} more</span>}
                      </div>
                    )}
                  </td>
                  <td className="actions">
                    {!isMe && (
                      <>
                        <button onClick={() => openEditor(m)}>Assign products</button>
                        <button className="danger" onClick={() => handleRemove(m)}>
                          Remove
                        </button>
                      </>
                    )}
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
    </>
  )
}
