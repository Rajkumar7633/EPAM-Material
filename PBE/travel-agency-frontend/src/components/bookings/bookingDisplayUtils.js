/** Extract duration label from "Feb 10, 2025 (7 days)" style strings */
export function parseDurationFromDateString(dateStr) {
  if (!dateStr || typeof dateStr !== 'string') return null;
  const match = dateStr.match(/\(([^)]+)\)\s*$/);
  return match ? match[1].trim() : null;
}

export function getBookingDuration(tourDetails) {
  if (!tourDetails) return null;
  if (tourDetails.duration) return tourDetails.duration;
  return parseDurationFromDateString(tourDetails.date);
}

export function getBookingContactEmail(detail) {
  if (!detail) return null;
  const email = detail.customerDetails?.email || detail.contactEmail;
  return email && String(email).trim() ? String(email).trim() : null;
}
