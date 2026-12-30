export function formatCurrency(amount) {
  const num = Number(amount || 0);
  if (num === 0) return 'FREE';
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(num);
}

export function formatDateTime(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatDateShort(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

export function statusBadgeClass(status) {
  switch (status) {
    case 'PUBLISHED':
    case 'VALID':
    case 'CONFIRMED':
    case 'COMPLETED':
      return 'badge-success';
    case 'CHECKED_IN':
      return 'badge-primary';
    case 'PENDING_PAYMENT':
    case 'DRAFT':
    case 'SOLD_OUT':
      return 'badge-warning';
    case 'CANCELLED':
    case 'FAILED':
      return 'badge-danger';
    default:
      return 'badge-neutral';
  }
}
