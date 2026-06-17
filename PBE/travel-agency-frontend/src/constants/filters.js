export const ALL_DESTINATIONS = [
  "Punta Cana, Dominican Republic",
  "Barahona, Dominican Republic",
  "Dolomites, Italy",
  "Ao Nang, Thailand",
  "Mediterranean Sea",
  "Bali, Indonesia",
  "Maldives",
  "Santorini, Greece",
  "Machu Picchu, Peru",
  "Serengeti, Tanzania",
];

export const MEAL_OPTIONS = [
  "Breakfast (BB)",
  "Half-board (HB)",
  "Full-board (HB)",
  "All inclusive (AI)",
];

export const TOUR_TYPES = ["Resorts", "Cruises", "Hikes"];

export const SORT_OPTIONS = [
  "Top rated first",
  "Price: low to high",
  "Price: high to low",
];

export const DURATION_OPTIONS = ["1-3 days", "4-7 days", "8-12 days", "13+ days"];

export const DURATION_DAYS_MAP = {
  "1-3 days": 2,
  "4-7 days": 5,
  "8-12 days": 10,
  "13+ days": 14,
};

/** Inclusive calendar days between two dates (same calendar day => 1). */
export function daySpanInclusive(start, end) {
  if (!start || !end) return 0;
  const s = new Date(start.getFullYear(), start.getMonth(), start.getDate());
  const e = new Date(end.getFullYear(), end.getMonth(), end.getDate());
  return Math.round((e.getTime() - s.getTime()) / 86400000) + 1;
}

/** Pick duration bucket from inclusive day count (must match DURATION_OPTIONS). */
export function inferDurationOptionFromInclusiveDays(inclusiveDays) {
  if (inclusiveDays <= 0) return '';
  if (inclusiveDays <= 3) return '1-3 days';
  if (inclusiveDays <= 7) return '4-7 days';
  if (inclusiveDays <= 12) return '8-12 days';
  return '13+ days';
}

/** End date at local midnight + offsetDays calendar days from start (matches DURATION_DAYS_MAP). */
export function endDateFromStartAndOffsetDays(start, offsetDays) {
  const s = new Date(start.getFullYear(), start.getMonth(), start.getDate());
  return new Date(s.getTime() + offsetDays * 86400000);
}
