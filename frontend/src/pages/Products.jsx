import { useEffect, useMemo, useState } from 'react'
import api, { getErrorMessage } from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'
import ProductForm from '../components/ProductForm.jsx'
import StockAdjuster from '../components/StockAdjuster.jsx'

export default function Products() {
  const { user } = useAuth()
  const isAdmin = user.role === 'ADMIN'

  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [lowOnly, setLowOnly] = useState(false)
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(10)
  // null = form closed, {} = adding a new product, a product object = editing it
  const [editing, setEditing] = useState(null)

  async function load() {
    try {
      const { data } = await api.get('/products')
      setProducts(data)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase()
    return products.filter((p) => {
      if (lowOnly && !p.lowStock) return false
      if (!q) return true
      return [p.name, p.sku, p.category].some((v) => v && v.toLowerCase().includes(q))
    })
  }, [products, search, lowOnly])

  // Pagination (done in the browser; fine for hundreds of products)
  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize))
  const currentPage = Math.min(page, totalPages)
  const firstIndex = (currentPage - 1) * pageSize
  const visible = filtered.slice(firstIndex, firstIndex + pageSize)

  // Throws on failure so the form can show the message.
  async function handleSave(payload) {
    if (editing.id) {
      await api.put(`/products/${editing.id}`, payload)
    } else {
      await api.post('/products', payload)
    }
    setEditing(null)
    await load()
  }

  async function handleAdjust(product, change) {
    setError('')
    try {
      const { data } = await api.patch(`/products/${product.id}/stock`, { change })
      setProducts((list) => list.map((p) => (p.id === data.id ? data : p)))
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  async function handleDelete(product) {
    if (!window.confirm(`Delete "${product.name}"? This cannot be undone.`)) return
    setError('')
    try {
      await api.delete(`/products/${product.id}`)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  return (
    <>
      <div className="page-header">
        <h1>Products</h1>
        {isAdmin && !editing && <button onClick={() => setEditing({})}>+ Add product</button>}
      </div>

      {error && <p className="error">{error}</p>}

      {editing && (
        <ProductForm
          key={editing.id ?? 'new'}
          initial={editing}
          onSubmit={handleSave}
          onCancel={() => setEditing(null)}
        />
      )}

      <div className="toolbar">
        <input
          className="search"
          placeholder="Search by name, SKU or category"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value)
            setPage(1)
          }}
        />
        <label className="checkbox">
          <input type="checkbox" checked={lowOnly} onChange={(e) => {
              setLowOnly(e.target.checked)
              setPage(1)
            }} />
          Low stock only
        </label>
      </div>

      <div className="card table-wrap">
        {loading ? (
          <p>Loading...</p>
        ) : filtered.length === 0 ? (
          <p className="muted">
            {products.length === 0
              ? isAdmin
                ? 'No products yet. Click "Add product" to create the first one.'
                : 'No products yet.'
              : 'No products match your filters.'}
          </p>
        ) : (
          <>
          <table>
            <thead>
              <tr>
                <th>SKU</th>
                <th>Name</th>
                <th>Category</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Adjust stock</th>
                {isAdmin && <th></th>}
              </tr>
            </thead>
            <tbody>
              {visible.map((p) => (
                <tr key={p.id}>
                  <td>{p.sku}</td>
                  <td>
                    {p.name}
                    {p.description && <div className="muted small">{p.description}</div>}
                  </td>
                  <td>{p.category || <span className="muted">-</span>}</td>
                  <td>{Number(p.price).toFixed(2)}</td>
                  <td>
                    <strong>{p.quantity}</strong>{' '}
                    {p.lowStock ? (
                      <span className="badge low">{p.quantity === 0 ? 'OUT' : 'LOW'}</span>
                    ) : null}
                  </td>
                  <td>
                    <StockAdjuster onAdjust={(change) => handleAdjust(p, change)} />
                  </td>
                  {isAdmin && (
                    <td className="actions">
                      <button className="secondary" onClick={() => setEditing(p)}>
                        Edit
                      </button>
                      <button className="danger" onClick={() => handleDelete(p)}>
                        Delete
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>

          <div className="pagination">
            <span className="muted">
              Showing {firstIndex + 1}-{firstIndex + visible.length} of {filtered.length}
            </span>
            <div className="pagination-controls">
              <label className="checkbox">
                Rows per page
                <select
                  value={pageSize}
                  onChange={(e) => {
                    setPageSize(Number(e.target.value))
                    setPage(1)
                  }}
                >
                  <option value={10}>10</option>
                  <option value={25}>25</option>
                  <option value={50}>50</option>
                </select>
              </label>
              <button className="secondary" disabled={currentPage <= 1} onClick={() => setPage(currentPage - 1)}>
                Previous
              </button>
              <span>
                Page {currentPage} of {totalPages}
              </span>
              <button
                className="secondary"
                disabled={currentPage >= totalPages}
                onClick={() => setPage(currentPage + 1)}
              >
                Next
              </button>
            </div>
          </div>
          </>
        )}
      </div>
    </>
  )
}
