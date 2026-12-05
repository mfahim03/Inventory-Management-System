import { useEffect, useMemo, useState } from 'react'
import api, { getErrorMessage } from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'
import ProductForm from '../components/ProductForm.jsx'
import StockAdjuster from '../components/StockAdjuster.jsx'

export default function Products() {
  const { user } = useAuth()
  const isAdmin = user.role === 'ADMIN'

  const [products, setProducts] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [lowOnly, setLowOnly] = useState(false)
  const [mineOnly, setMineOnly] = useState(false)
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
    if (isAdmin) {
      api
        .get('/departments')
        .then(({ data }) => setDepartments(data))
        .catch(() => {})
    }
  }, [isAdmin])

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase()
    return products.filter((p) => {
      if (lowOnly && !p.lowStock) return false
      if (mineOnly && !p.canAdjust) return false
      if (!q) return true
      return [p.name, p.sku, p.category, p.departmentName].some((v) => v && v.toLowerCase().includes(q))
    })
  }, [products, search, lowOnly, mineOnly])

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
    if (!window.confirm(`Delete "${product.name}"? This also removes its stock history. This cannot be undone.`)) return
    setError('')
    try {
      await api.delete(`/products/${product.id}`)
      await load()
    } catch (err) {
      setError(getErrorMessage(err))
    }
  }

  const emptyMessage = () => {
    if (products.length > 0) return 'No products match your filters.'
    if (isAdmin) return 'No products yet. Click "Add product" to create the first one.'
    if (!user.departmentName) return 'You are not in a department yet, so there are no products to show.'
    return 'There are no products in your department yet.'
  }

  return (
    <>
      <div className="page-header">
        <h1>Products</h1>
        {isAdmin && !editing && <button onClick={() => setEditing({})}>+ Add product</button>}
      </div>

      {!isAdmin && user.departmentName && (
        <p className="muted">
          Showing products of the <strong>{user.departmentName}</strong> department.
          {user.role === 'STAFF' && ' You can adjust stock only for products assigned to you.'}
        </p>
      )}

      {error && <p className="error">{error}</p>}

      {editing && (
        <ProductForm
          key={editing.id ?? 'new'}
          initial={editing}
          departments={departments}
          onSubmit={handleSave}
          onCancel={() => setEditing(null)}
        />
      )}

      <div className="toolbar">
        <input
          className="search"
          placeholder="Search by name, SKU, category or department"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value)
            setPage(1)
          }}
        />
        <label className="checkbox">
          <input
            type="checkbox"
            checked={lowOnly}
            onChange={(e) => {
              setLowOnly(e.target.checked)
              setPage(1)
            }}
          />
          Low stock only
        </label>
        {user.role === 'STAFF' && (
          <label className="checkbox">
            <input
              type="checkbox"
              checked={mineOnly}
              onChange={(e) => {
                setMineOnly(e.target.checked)
                setPage(1)
              }}
            />
            My products only
          </label>
        )}
      </div>

      <div className="card table-wrap">
        {loading ? (
          <p>Loading...</p>
        ) : filtered.length === 0 ? (
          <p className="muted">{emptyMessage()}</p>
        ) : (
          <>
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Name</th>
                  <th>Department</th>
                  <th>Price</th>
                  <th>Stock</th>
                  <th>Responsible</th>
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
                      <div className="muted small">{p.category}</div>
                    </td>
                    <td>{p.departmentName || <span className="muted">Unassigned</span>}</td>
                    <td>{Number(p.price).toFixed(2)}</td>
                    <td>
                      <strong>{p.quantity}</strong>{' '}
                      {p.lowStock ? <span className="badge low">{p.quantity === 0 ? 'OUT' : 'LOW'}</span> : null}
                    </td>
                    <td>
                      {p.managers.length === 0 ? (
                        <span className="muted">-</span>
                      ) : (
                        <div className="chips">
                          {p.managers.map((m) => (
                            <span key={m.id} className="chip" title={`@${m.username}`}>
                              {m.fullName}
                            </span>
                          ))}
                        </div>
                      )}
                    </td>
                    <td>
                      {p.canAdjust ? (
                        <StockAdjuster onAdjust={(change) => handleAdjust(p, change)} />
                      ) : (
                        <span className="muted small">View only</span>
                      )}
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
