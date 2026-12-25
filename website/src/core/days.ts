/** The number of the local day since 1970, so a day ends at midnight where you are. */
export const dayNumber = (date = new Date()) =>
  Math.floor(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()) / 86_400_000);

export const dayDate = (day: number) => new Date(day * 86_400_000);

/** Days in a row. Today still being empty does not break it. */
export function streak(days: Set<number>, today: number): number {
  let day = days.has(today) ? today : today - 1;
  let length = 0;
  while (days.has(day--)) length++;
  return length;
}

export function longest(days: Set<number>): number {
  let best = 0;
  for (const day of days) {
    if (days.has(day - 1)) continue;
    let length = 1;
    while (days.has(day + length)) length++;
    best = Math.max(best, length);
  }
  return best;
}
