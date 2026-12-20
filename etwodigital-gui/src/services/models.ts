export const fields: Record<string, string[]> = {
  customer: [
    "company",
    "contact",
    "email",
    "phone",
    "address",
    "vat",
    "website",
    "notes",
    "status",
  ],
  contract: [
    "customerId",
    "title",
    "category",
    "amount",
    "cycle",
    "startDate",
    "endDate",
    "notice",
    "renewal",
  ],
  infrastructure: ["title", "amount", "cycle", "startDate", "endDate", "mode"],
  assignment: [
    "infrastructureId",
    "customerId",
    "startDate",
    "endDate",
    "percent",
  ],
  expense: [
    "customerId",
    "title",
    "category",
    "amount",
    "cycle",
    "startDate",
    "endDate",
  ],
  income: ["customerId", "title", "amount", "startDate"],
  inquiry: [
    "contact",
    "company",
    "email",
    "phone",
    "interests",
    "budget",
    "notes",
    "status",
  ],
};
export const pages: Record<string, string> = {
  dashboard: "Übersicht",
  finance: "Finanzübersicht",
  inquiry: "Anfragen",
  customer: "Kunden",
  contract: "Verträge",
  income: "Zahlungseingänge",
  expense: "Ausgaben",
  infrastructure: "Infrastruktur",
  assignment: "Zuordnungen",
};
export const labels: Record<string, string> = {
  createdAt: "Eingang",
  officeMailStatus: "Interne E-Mail",
  confirmationMailStatus: "Bestätigung",
  company: "Unternehmen",
  contact: "Ansprechpartner",
  email: "E-Mail",
  phone: "Telefon",
  address: "Adresse",
  vat: "UID",
  website: "Website",
  notes: "Notizen / Nachricht",
  status: "Status",
  customerId: "Kunde",
  title: "Bezeichnung",
  category: "Kategorie",
  amount: "Betrag (€)",
  cycle: "Intervall",
  startDate: "Beginn / Datum",
  endDate: "Ende (inklusive)",
  notice: "Kündigungsfrist",
  renewal: "Automatische Verlängerung",
  mode: "Kostenverteilung",
  infrastructureId: "Ressource",
  percent: "Anteil (%)",
  interests: "Leistungen",
  budget: "Budget",
};
export const options: Record<string, string[]> = {
  customer: ["Aktiv", "Interessent", "Inaktiv", "Archiviert"],
  inquiry: [
    "Neu",
    "Kontaktiert",
    "Erstgespräch",
    "Angebot",
    "Verhandlung",
    "Gewonnen",
    "Verloren",
  ],
  mode: ["Gleichmäßig", "Prozentual", "Direkt"],
  cycle: ["Monatlich", "Einmalig", "Quartalsweise", "Halbjährlich", "Jährlich"],
};
export type Row = Record<string, any>;
export interface Totals {
  items: {
    source: "expense" | "infrastructure";
    id: number;
    title: string;
    cents: number;
    reason: string;
  }[];
  recurring: number;
  once: number;
  paid: number;
  costs: number;
  shares: Record<string, number>;
}
export const money = (cents: number) =>
  new Intl.NumberFormat("de-AT", { style: "currency", currency: "EUR" }).format(
    cents / 100,
  );
export const today = new Date(
  Date.now() - new Date().getTimezoneOffset() * 60000,
)
  .toISOString()
  .slice(0, 10);
