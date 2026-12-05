import { useState } from 'react'
import { getErrorMessage } from '../api/axios'

/**
 * Used for both "Add product" and "Edit product" (admin only).
 * `initial` is {} for a new product, or the existing product when editing.
 * `onSubmit(payload)` should return a promise; if it throws, the message is shown here.
 */
export default function ProductForm({ initial, departments, onSubmit, onCancel }) {
  const isEdit = !!initial.id
  const [form, setForm] = useState({
    sku: initial.sku ?? '',
    name: initial.name ?? '',
    category: initial.category ?? '',
    description: initial.description ?? '',
    quantity: initial.quantity ?? 0,
    reorderLevel: initial.reorderLevel ?? 0,
    price: initial.price ?? '',
    departmentId: initial.departmentId ?? '',
  })
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSaving(true)
    try {
      await onSubmit({
        sku: form.sku,
        name: form.name,
        category: form.category,
        description: form.description,
        quantity: Number(form.quantity),
        reorderLevel: Number(form.reorderLevel),
        price: Number(form.price),
        departmentId: form.departmentId === '' ? null : Number(form.departmentId),
      })
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="card product-form" onSubmit={handleSubmit}>
      <h3>{isEdit ? `Edit ${initial.name}` : 'Add product'}</h3>
      {error && <p className="error">{error}</p>}

      <div className="form-grid">
        <label>
          SKU
          <input value={form.sku} onChange={update('sku')} placeholder="e.g. LAP-001" required />
        </label>
        <label>
          Name
          <input value={form.name} onChange={update('name')} required />
        </label>
        <label>
          Category
          <input value={form.category} onChange={update('category')} placeholder="e.g. Electronics" />
        </label>
        <label>
          Department
          <select value={form.departmentId} onChange={update('departmentId')}>
            <option value="">Unassigned (admins only)</option>
            {departments.map((d) => (
              <option key={d.id} value={d.id}>
                {d.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          Price
          <input type="number" min="0" step="0.01" value={form.price} onChange={update('price')} required />
        </label>
        <label>
          Quantity in stock
          <input type="number" min="0" step="1" value={form.quantity} onChange={update('quantity')} required />
        </label>
        <label>
          Reorder level (low-stock warning at or below)
          <input type="number" min="0" step="1" value={form.reorderLevel} onChange={update('reorderLevel')} required />
        </label>
      </div>

      <label>
        Description
        <textarea rows="2" value={form.description} onChange={update('description')} />
      </label>

      <div className="form-actions">
        <button type="submit" disabled={saving}>
          {saving ? 'Saving...' : isEdit ? 'Save changes' : 'Add product'}
        </button>
        <button type="button" className="secondary" onClick={onCancel}>
          Cancel
        </button>
      </div>
    </form>
  )
}
