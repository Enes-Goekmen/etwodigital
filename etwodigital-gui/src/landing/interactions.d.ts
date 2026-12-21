export interface LandingContact {
  contact: string;
  email: string;
  phone: string;
  interests: string;
  notes: string;
  consent: boolean;
  websiteUrl: string;
}
export function mountLanding(
  root: HTMLElement,
  submitContact: (data: LandingContact) => Promise<{ id: number }>,
): () => void;
