export function formatDateDisplay(isoDate) {
  if (!isoDate) return '';
  const date = new Date(isoDate);
  return date.toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
}

export function formatDateShort(isoDate) {
  if (!isoDate) return '';
  const date = new Date(isoDate);
  return `${date.toLocaleString('en', { month: 'short' })} ${date.getDate()}`;
}

export function canCancelFree(tourStartDate) {
  if (!tourStartDate) return false;
  const start = new Date(tourStartDate);
  const now = new Date();
  const diffMs = start.getTime() - now.getTime();
  const diffDays = Math.ceil(diffMs / (1000 * 60 * 60 * 24));
  return diffDays >= 10;
}

export function getFreeCancellationDate(tourStartDate) {
  if (!tourStartDate) return null;
  const start = new Date(tourStartDate);
  start.setDate(start.getDate() - 10);
  return start.toISOString().split('T')[0];
}

export function calculateTotalPrice(basePrice, duration, guests, mealSupplement, durationDays) {
  const base = Number.parseInt(String(basePrice).replaceAll(/\D/g, ''), 10) || 0;
  const supplement = Number.parseInt(String(mealSupplement).replaceAll(/\D/g, ''), 10) || 0;
  const days = Number.parseInt(String(durationDays).replaceAll(/\D/g, ''), 10) || 0;
  const totalGuests = (guests?.adult || 1) + (guests?.children || 0);
  return (base + supplement * days) * totalGuests;
}
