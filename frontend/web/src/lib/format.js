import { format } from 'date-fns';

export function currency(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return '0 ₫';
  }

  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(Number(value));
}

export function dateLabel(value, pattern = 'dd/MM/yyyy') {
  if (!value) {
    return '--';
  }

  return format(new Date(value), pattern);
}

export function monthLabel(value) {
  if (!value) {
    return '--';
  }

  return format(new Date(value), 'MM/yyyy');
}
