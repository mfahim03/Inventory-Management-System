import { useState } from 'react'

/** Small "add / remove stock" control shown on every product row. */
export default function StockAdjuster({ onAdjust }) {
  const [amount, setAmount] = useState(1)
  const [busy, setBusy] = useState(false)

  async function apply(sign) {
    const n = Number(amount)
    if (!Number.isInteger(n) || n < 1) return
    setBusy(true)
    try {
      await onAdjust(sign * n)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="stock-adjuster">
      <button className="secondary" disabled={busy} onClick={() => apply(-1)} title="Remove stock">
        &minus;
      </button>
      <input
        type="number"
        min="1"
        step="1"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
        aria-label="Amount"
      />
      <button disabled={busy} onClick={() => apply(1)} title="Add stock">
        +
      </button>
    </div>
  )
}
