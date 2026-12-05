import { useEffect, useState } from 'react'
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import api, { getErrorMessage } from '../api/axios'
import { useAuth } from '../auth/AuthContext.jsx'

const PERIODS = [
  { key: 'daily', label: 'Daily', hint: 'Last 14 days' },
  { key: 'weekly', label: 'Weekly', hint: 'Last 12 weeks (weeks start on Monday)' },
  { key: 'monthly', label: 'Monthly', hint: 'Last 12 months' },
  { key: 'yearly', label: 'Yearly', hint: 'Last 5 years' },
]

const IN_COLOR = '#16a34a'
const OUT_COLOR = '#dc2626'

export default function Reports() {
  const { user } = useAuth()
  const isAdmin = user.role === 'ADMIN'

  const [period, setPeriod] = useState('daily')
  const [departmentId, setDepartmentId] = useState('') // admins only; '' = all departments
  const [departments, setDepartments] = useState([])
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!isAdmin) return
    api
      .get('/departments')
      .then(({ data }) => setDepartments(data))
      .catch(() => {})
  }, [isAdmin])

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError('')
    api
      .get('/reports/stock', { params: { period, departmentId: departmentId || undefined } })
      .then(({ data }) => {
        if (!cancelled) setReport(data)
      })
      .catch((err) => {
        if (!cancelled) setError(getErrorMessage(err))
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [period, departmentId])

  const current = PERIODS.find((p) => p.key === period)
  const hasMovements = report && report.summary.adjustments > 0

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Stock report</h1>
          <p className="muted">
            {report ? report.scope : '...'} &middot; {current.hint}
          </p>
        </div>
        <button className="secondary no-print" onClick={() => window.print()}>
          Print / Save as PDF
        </button>
      </div>

      <div className="toolbar no-print">
        <div className="tabs">
          {PERIODS.map((p) => (
            <button
              key={p.key}
              className={`tab ${p.key === period ? 'active' : ''}`}
              onClick={() => setPeriod(p.key)}
            >
              {p.label}
            </button>
          ))}
        </div>
        {isAdmin && (
          <select value={departmentId} onChange={(e) => setDepartmentId(e.target.value)}>
            <option value="">All departments</option>
            {departments.map((d) => (
              <option key={d.id} value={d.id}>
                {d.name}
              </option>
            ))}
          </select>
        )}
      </div>

      {error && <p className="error">{error}</p>}
      {loading && !report && <p>Loading...</p>}

      {report && (
        <>
          <div className="stats">
            <div className="card stat">
              <span className="stat-label">Stock added</span>
              <span className="stat-value" style={{ color: IN_COLOR }}>
                +{report.summary.stockIn}
              </span>
            </div>
            <div className="card stat">
              <span className="stat-label">Stock removed</span>
              <span className="stat-value" style={{ color: OUT_COLOR }}>
                -{report.summary.stockOut}
              </span>
            </div>
            <div className="card stat">
              <span className="stat-label">Net change</span>
              <span className="stat-value">
                {report.summary.net > 0 ? '+' : ''}
                {report.summary.net}
              </span>
            </div>
            <div className="card stat">
              <span className="stat-label">Adjustments made</span>
              <span className="stat-value">{report.summary.adjustments}</span>
            </div>
            <div className="card stat">
              <span className="stat-label">Low / out of stock now</span>
              <span className={`stat-value ${report.summary.lowStockCount > 0 ? 'warn' : ''}`}>
                {report.summary.lowStockCount}
              </span>
              <span className="muted small">of {report.summary.totalProducts} products</span>
            </div>
          </div>

          {!hasMovements && (
            <p className="notice">
              No stock movements in this period yet. Use the + and - buttons on the Products page and they will show
              up here.
            </p>
          )}

          <div className="card">
            <h3>Stock in vs stock out</h3>
            <div className="chart-box">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={report.buckets} margin={{ top: 8, right: 16, left: 0, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="label" tick={{ fontSize: 12 }} />
                  <YAxis allowDecimals={false} />
                  <Tooltip />
                  <Legend />
                  <Bar dataKey="stockIn" name="Stock in" fill={IN_COLOR} radius={[3, 3, 0, 0]} />
                  <Bar dataKey="stockOut" name="Stock out" fill={OUT_COLOR} radius={[3, 3, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="grid">
            <div className="card">
              <h3>Most active products</h3>
              {report.topProducts.length === 0 ? (
                <p className="muted">No activity in this period.</p>
              ) : (
                <div className="chart-box small-chart">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={report.topProducts} layout="vertical" margin={{ top: 4, right: 16, left: 8, bottom: 0 }}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis type="number" allowDecimals={false} />
                      <YAxis type="category" dataKey="name" width={150} tick={{ fontSize: 12 }} />
                      <Tooltip />
                      <Legend />
                      <Bar dataKey="stockIn" name="Stock in" fill={IN_COLOR} />
                      <Bar dataKey="stockOut" name="Stock out" fill={OUT_COLOR} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              )}
            </div>

            <div className="card">
              <h3>Staff activity</h3>
              {report.staff.length === 0 ? (
                <p className="muted">No activity in this period.</p>
              ) : (
                <table>
                  <thead>
                    <tr>
                      <th>Name</th>
                      <th>Adjustments</th>
                      <th>In</th>
                      <th>Out</th>
                    </tr>
                  </thead>
                  <tbody>
                    {report.staff.map((s) => (
                      <tr key={s.name}>
                        <td>{s.name}</td>
                        <td>{s.adjustments}</td>
                        <td>+{s.stockIn}</td>
                        <td>-{s.stockOut}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          </div>

          <div className="card">
            <h3>Needs attention (current stock)</h3>
            {report.lowStock.length === 0 ? (
              <p className="muted">Nothing is below its reorder level.</p>
            ) : (
              <table>
                <thead>
                  <tr>
                    <th>SKU</th>
                    <th>Product</th>
                    <th>In stock</th>
                    <th>Reorder level</th>
                  </tr>
                </thead>
                <tbody>
                  {report.lowStock.map((p) => (
                    <tr key={p.sku}>
                      <td>{p.sku}</td>
                      <td>{p.name}</td>
                      <td>
                        <strong>{p.quantity}</strong>{' '}
                        <span className="badge low">{p.quantity === 0 ? 'OUT' : 'LOW'}</span>
                      </td>
                      <td>{p.reorderLevel}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}
    </>
  )
}
