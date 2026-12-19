import type { Row } from "./models";

const names = [
  "Jänner",
  "Februar",
  "März",
  "April",
  "Mai",
  "Juni",
  "Juli",
  "August",
  "September",
  "Oktober",
  "November",
  "Dezember",
];
type Booking = {
  date: string;
  title: string;
  customer: string;
  source: string;
  cents: number;
};

export function annualReport(db: Record<string, Row[]>, year: number) {
  const customers = new Map((db.customer ?? []).map((c) => [c.id, c.company]));
  const months = names.map((name) => ({
    name,
    income: 0,
    expense: 0,
    balance: 0,
    entries: [] as Booking[],
  }));
  // Use each source record once. Contracts and allocation shares are planning data.
  for (const [key, source] of Object.entries({
    income: "Zahlungseingang",
    expense: "Ausgabe",
    infrastructure: "Infrastruktur",
  })) {
    for (const row of db[key] ?? []) {
      const [y, m] = row.startDate.split("-").map(Number);
      if (y !== year) continue;
      const month = months[m - 1];
      const cents = Math.round(Number(row.amount) * 100);
      const incoming = key === "income";
      if (incoming) month.income += cents;
      else month.expense += cents;
      month.balance = month.income - month.expense;
      month.entries.push({
        date: row.startDate,
        title: row.title,
        customer: customers.get(row.customerId) ?? "Agentur",
        source,
        cents: incoming ? cents : -cents,
      });
    }
  }
  let income = 0,
    expense = 0;
  for (const month of months) {
    month.entries.sort((a, b) => a.date.localeCompare(b.date));
    income += month.income;
    expense += month.expense;
  }
  return { months, income, expense, balance: income - expense };
}
