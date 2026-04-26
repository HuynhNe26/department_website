import { currency } from '../lib/format.js';

export function StatCard({ label, value, helper, type = 'number' }) {
  const displayValue = type === 'currency' ? currency(value) : value ?? '--';

  return (
    <article className="stat-card">
      <span>{label}</span>
      <strong>{displayValue}</strong>
      <small>{helper}</small>
    </article>
  );
}
