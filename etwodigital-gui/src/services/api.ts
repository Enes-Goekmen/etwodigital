import { defineStore } from "pinia";
export const useSession = defineStore("session", {
  state: () => ({ user: "", token: "" }),
  actions: {
    async refresh() {
      const res = await fetch("/api/token", { cache: "no-store" });
      if (!res.ok) throw Error("Server nicht erreichbar.");
      Object.assign(this, await res.json());
    },
    async api(path: string, method = "GET", body?: unknown) {
      if (!this.token) await this.refresh();
      const login = body instanceof URLSearchParams;
      const response = await fetch("/api/" + path, {
        method,
        headers: {
          "X-CSRF-TOKEN": this.token,
          "Content-Type": login
            ? "application/x-www-form-urlencoded"
            : "application/json",
        },
        body: login ? body : JSON.stringify(body),
      });
      if (response.status === 401 || response.status === 403) {
        this.user = "";
        this.token = "";
        throw Error("Bitte Zugangsdaten prüfen und erneut anmelden.");
      }
      const content = await response.text();
      if (response.status === 429) throw Error("Zu viele Anfragen. Bitte versuche es später erneut.");
      if (!response.ok)
        throw Error(
          content && !content.startsWith("{") && content.length < 120
            ? content
            : "Eingaben und Verknüpfungen prüfen.",
        );
      return content ? JSON.parse(content) : null;
    },
  },
});
