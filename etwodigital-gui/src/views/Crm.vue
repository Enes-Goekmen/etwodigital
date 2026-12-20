<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import Logo from "../components/Logo.vue";
import ProfileSettings from "../components/ProfileSettings.vue";
import Finance from "../components/Finance.vue";
import ConfirmationToast from "../components/ConfirmationToast.vue";
const profile = ref({ firstName: "", lastName: "" });
import { useSession } from "../services/api";
import {
  fields,
  labels,
  options,
  pages,
  today,
  money,
  type Row,
  type Totals,
} from "../services/models";
import "../styles/crm.css";
const session = useSession(),
  route = useRoute(),
  router = useRouter();
const page = computed(() => String(route.params.page || "dashboard"));
const db = ref<Record<string, Row[]>>({}),
  totals = ref<Record<string, Totals>>({});
const month = ref(today.slice(0, 7)),
  year = ref(Number(today.slice(0, 4))),
  query = ref(""),
  error = ref(""),
  busy = ref(false),
  ready = ref(false);
const modal = ref<HTMLDialogElement>(),
  draft = ref<Row>({}),
  selected = ref(0);
const confirmation = ref<InstanceType<typeof ConfirmationToast>>();
const entries = computed(() =>
  (db.value[page.value] || []).filter((row) =>
    Object.keys(row).some((k) =>
      format(k, row[k]).toLowerCase().includes(query.value.toLowerCase()),
    ),
  ),
);
const customers = computed(() => db.value.customer || []);
const resources = computed(() => db.value.infrastructure || []);
const overview = computed(() => {
  const all = Object.values(totals.value);
  const sum = (k: "recurring" | "once" | "paid" | "costs") =>
    all.reduce((a, t) => a + t[k], 0);
  return {
    Vertragsumsatz: sum("recurring"),
    Einmalig: sum("once"),
    Kosten: sum("costs"),
    Planüberschuss: sum("recurring") + sum("once") - sum("costs"),
    Zahlungseingänge: sum("paid"),
  };
});
const breakdown = computed(() =>
  Object.entries(totals.value).map(([id, t]) => ({
    id,
    t,
    name: format("customerId", Number(id)),
  })),
);
const singular: Record<string, string> = {
  customer: "Kunde",
  inquiry: "Anfrage",
  contract: "Vertrag",
  expense: "Ausgabe",
  income: "Zahlung",
  assignment: "Zuordnung",
  infrastructure: "Ressource",
};
const columns = computed(
  () =>
    page.value === "inquiry" ? ["createdAt", "contact", "company", "email", "interests", "status", "officeMailStatus", "confirmationMailStatus"] : fields[page.value]?.filter(
      (k) =>
        ![
          "notes",
          "vat",
          "website",
          "address",
          "renewal",
          "notice",
          "budget",
        ].includes(k),
    ) || [],
);
const plan = computed(
  () => overview.value.Vertragsumsatz + overview.value.Einmalig,
);
const costRows = computed(() =>
  breakdown.value.flatMap(({ name, id, t }) =>
    (t.items || []).map((item) => ({ ...item, name, owner: id })),
  ),
);
const newRequests = computed(
  () => db.value.inquiry?.filter((r) => r.status === "Neu").length || 0,
);
const currentInquiry = computed(() => db.value.inquiry?.find((r) => r.id === draft.value.id) ?? draft.value);
const mailLabels: Record<string, string> = { PENDING: "Ausstehend", SENDING: "Wird gesendet", SENT: "Gesendet", FAILED: "Versand prüfen" };
function isMailStatus(key: string) {
  return key === "officeMailStatus" || key === "confirmationMailStatus";
}
function mailClass(value: string) {
  return value === "SENT" ? "mail-sent" : value === "FAILED" ? "mail-failed" : value ? "mail-pending" : "";
}
async function openCost(source: string, id: number) {
  const row = db.value[source]?.find((r) => r.id === id);
  await router.push("/admin/" + source);
  if (row) edit(row);
}
function format(key: string, v: any): string {
  if (isMailStatus(key)) return mailLabels[v] || "–";
  if (key === "createdAt") return v ? new Intl.DateTimeFormat("de-AT", { dateStyle: "short", timeStyle: "short", timeZone: "Europe/Vienna" }).format(new Date(v)) : "–";
  if (key === "customerId")
    return customers.value.find((c) => c.id === v)?.company || "Agentur";
  if (key === "infrastructureId")
    return resources.value.find((r) => r.id === Number(v))?.title || "–";
  if (key === "amount") return money(v * 100);
  if (key === "percent" && v) return v + " %";
  if (typeof v === "boolean") return v ? "Ja" : "Nein";
  return String(v ?? "–");
}
async function run(action: () => Promise<void>) {
  busy.value = true;
  error.value = "";
  try {
    await action();
  } catch (e) {
    error.value = e instanceof Error ? e.message : "Fehler";
  } finally {
    busy.value = false;
    ready.value = true;
  }
}
async function load() {
  const rows = await Promise.all(
    Object.keys(fields).map(async (k) => [k, await session.api(k)]),
  );
  db.value = Object.fromEntries(rows);
  await report();
}
async function refreshInquiries() {
  db.value.inquiry = await session.api("inquiry");
}
async function report() {
  if (month.value) totals.value = await session.api("dashboard/" + month.value);
}
async function start() {
  await session.refresh();
  if (!session.user) {
    await router.replace("/login");
    return;
  }
  if (route.path === "/login") await router.replace("/admin/dashboard");
  profile.value = await session.api("profile");
  await load();
}
let inquiryPoll: number | undefined;
onMounted(() => {
  run(start);
  inquiryPoll = window.setInterval(() => {
    if (session.user && ready.value && !busy.value && !document.hidden && ["inquiry", "dashboard"].includes(page.value))
      refreshInquiries().catch(() => { /* Manual refresh reports errors. */ });
  }, 15000);
});
onUnmounted(() => window.clearInterval(inquiryPoll));
watch(page, () => {
  query.value = "";
  selected.value = 0;
  confirmation.value?.dismiss();
  modal.value?.close();
  error.value = "";
  if (session.user && ready.value && !busy.value && ["inquiry", "dashboard"].includes(page.value)) run(refreshInquiries);
});
function login(e: Event) {
  const data = new FormData(e.target as HTMLFormElement);
  run(async () => {
    await session.api(
      "login",
      "POST",
      new URLSearchParams({
        username: String(data.get("username")).trim().toLowerCase(),
        password: String(data.get("password")),
      }),
    );
    await start();
  });
}
function logout() {
  run(async () => {
    await session.api("logout", "POST");
    session.$reset();
    db.value = {};
    totals.value = {};
    await router.replace("/login");
  });
}
function edit(row?: Row) {
  error.value = "";
  draft.value = row
    ? { ...row }
    : Object.fromEntries(
        fields[page.value].map((k) => [
          k,
          choices(k)?.[0] ??
            (k === "startDate" ? today : k === "renewal" ? false : null),
        ]),
      );
  modal.value?.showModal();
}
function choices(k: string) {
  return options[k === "status" ? page.value : k];
}
function required(k: string) {
  return (
    ["title", "amount", "category", "startDate", "infrastructureId"].includes(
      k,
    ) ||
    (k === "customerId" && page.value !== "expense") ||
    (page.value === "customer" && k === "company") ||
    (page.value === "inquiry" && ["email", "contact", "notes"].includes(k)) ||
    (k === "percent" && percentage.value)
  );
}
const percentage = computed(
  () =>
    resources.value.find((r) => r.id === draft.value.infrastructureId)?.mode ===
    "Prozentual",
);
async function save(remove = false) {
  if (busy.value) return;
  const targetPage = page.value;
  const id = draft.value.id;
  if (remove) {
    if (!id) return;
    const name = draft.value.company || draft.value.title || draft.value.contact;
    const accepted = await confirmation.value?.ask({
      title: `${singular[targetPage]} #${id} löschen?`,
      message: `${name ? `„${name}“ wird` : "Dieser Eintrag wird"} dauerhaft gelöscht. ${targetPage === "inquiry" ? "Das kann nicht rückgängig gemacht werden." : "Auch frühere Monatswerte können sich ändern."}`,
      confirmLabel: "Endgültig löschen",
      destructive: true,
    });
    if (!accepted || busy.value || !session.user || page.value !== targetPage || draft.value.id !== id || !modal.value?.open) return;
  }
  run(async () => {
    const data = { ...draft.value };
    for (const k of ["endDate", "percent"]) if (data[k] === "") data[k] = null;
    if (page.value === "assignment" && !percentage.value) data.percent = null;
    await session.api(
      targetPage + (id ? "/" + id : ""),
      remove ? "DELETE" : id ? "PUT" : "POST",
      remove ? undefined : data,
    );
    modal.value?.close();
    await load();
  });
}
function convert() {
  run(async () => {
    const id = await session.api(
      "inquiry/" + draft.value.id + "/convert",
      "POST",
    );
    modal.value?.close();
    await load();
    await router.push("/admin/customer");
    selected.value = id;
  });
}
</script>
<template>
  <div class="crm">
    <div v-if="!ready" class="login">Laden …</div>
    <form v-else-if="!session.user" class="login" @submit.prevent="login">
      <Logo />
      <h2>Mitarbeiter-Login</h2>
      <label
        >Benutzername<input
          autocomplete="username"
          autocapitalize="none"
          style="text-transform: lowercase"
          name="username"
          required
      /></label>
      <label
        >Passwort<input
          type="password"
          autocomplete="current-password"
          name="password"
          required
      /></label>
      <div role="alert">{{ error }}</div>
      <button class="pill" :disabled="busy">Anmelden ↗</button
      ><RouterLink to="/">← Zur Website</RouterLink>
    </form>
    <div v-else class="workspace">
      <aside>
        <Logo /><RouterLink
          v-for="(label, k) in pages"
          :to="'/admin/' + k"
          :key="k"
          >{{ label }} <span v-if="k === 'inquiry' && newRequests" class="badge inquiry-count">{{ newRequests }}</span></RouterLink
        >
        <ProfileSettings v-model="profile" />
        <button style="margin-top: 0" @click="logout">Abmelden</button>
      </aside>
      <div class="content">
        <p v-if="profile.firstName && page === 'dashboard'" class="welcome">
          Willkommen, {{ profile.firstName }} {{ profile.lastName }}!
        </p>
        <div class="toolbar">
          <h2>{{ pages[page] }}</h2>
          <button v-if="page === 'inquiry'" class="edit-row" :disabled="busy" @click="run(refreshInquiries)">Aktualisieren</button>
          <div class="year-switch" v-if="page === 'finance'">
            <button aria-label="Vorjahr" :disabled="year <= 1" @click="year--">
              ‹
            </button>
            <strong aria-live="polite">{{ year }}</strong>
            <button
              aria-label="Folgejahr"
              :disabled="year >= 9999"
              @click="year++"
            >
              ›
            </button>
          </div>
          <input
            v-if="page === 'dashboard' || page === 'customer'"
            type="month"
            v-model="month"
            @change="run(report)"
            aria-label="Monat"
          />
          <button class="pill" v-if="fields[page]" @click="edit()">
            ＋ {{ singular[page] }} anlegen
          </button>
        </div>
        <div role="alert">{{ error }}</div>
        <Finance v-if="page === 'finance'" :key="year" :year="year" :db="db" />
        <template v-else-if="page === 'dashboard'">
          <div class="summary">
            <article class="balance">
              <div>Planüberschuss</div>
              <strong>{{ money(overview.Planüberschuss) }}</strong>
              <div class="equation">
                {{ money(plan) }} Planumsatz −
                {{ money(overview.Kosten) }} Kosten
              </div>
            </article>
            <article class="panel figures">
              <div>
                <span>Vertragsumsatz</span
                ><b>{{ money(overview.Vertragsumsatz) }}</b>
              </div>
              <div>
                <span>Einmalige Verträge</span
                ><b>{{ money(overview.Einmalig) }}</b>
              </div>
              <div>
                <span>Kosten</span><b>{{ money(overview.Kosten) }}</b>
              </div>
            </article>
            <article class="panel payments">
              <div>Zahlungseingänge</div>
              <strong>{{ money(overview.Zahlungseingänge) }}</strong
              ><span>Separat vom Planumsatz</span>
            </article>
          </div>
          <div class="reports">
            <section class="panel">
              <div class="panel-title"><h3>Deckungsbeiträge</h3></div>
              <div class="scroll">
                <table class="numbers">
                  <thead>
                    <tr>
                      <th>Zuordnung</th>
                      <th>Planumsatz</th>
                      <th>Kosten</th>
                      <th>Beitrag</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="{ id, name, t } in breakdown" :key="id">
                      <td>
                        {{ name
                        }}<small v-if="id === '0'">Ohne Kundenzuordnung</small>
                      </td>
                      <td>{{ money(t.recurring + t.once) }}</td>
                      <td>{{ money(t.costs) }}</td>
                      <td
                        :class="{
                          loss: t.costs > t.recurring + t.once,
                          gain: t.costs < t.recurring + t.once,
                        }"
                      >
                        {{ money(t.recurring + t.once - t.costs) }}
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </section>
            <section class="panel">
              <div class="panel-title">
                <h3>Kosten im Detail</h3>
                <b>{{ money(overview.Kosten) }}</b>
              </div>
              <p class="empty" v-if="!costRows.length">
                Keine Kosten für diesen Monat.
              </p>
              <button
                v-for="line in costRows"
                :key="line.owner + line.source + line.id"
                class="costline"
                @click="openCost(line.source, line.id)"
              >
                <span
                  ><b>{{ line.title }}</b
                  ><small
                    >{{ pages[line.source] }} #{{ line.id }} ·
                    {{ line.name }}</small
                  ><small>{{ line.reason }}</small></span
                ><b>{{ money(line.cents) }} ↗</b>
              </button>
            </section>
          </div>
          <RouterLink class="panel inbox" to="/admin/inquiry"
            ><b
              >Neue Anfragen <span class="badge">{{ newRequests }}</span></b
            ><span>Posteingang öffnen ↗</span></RouterLink
          >
        </template>
        <template v-else-if="fields[page]">
          <p v-if="page === 'assignment'">
            Ressourcen Kunden zuweisen. Nicht verteilte Kosten bleiben bei der
            Agentur. Bei Änderungen die bisherige Zuordnung mit Enddatum
            abschließen.
          </p>
          <p v-if="page === 'customer'">
            Unternehmen für die Monatsdetails auswählen.
          </p>
          <section class="panel list">
            <div class="panel-title">
              <b
                >{{ entries.length }}
                {{ entries.length === 1 ? "Eintrag" : "Einträge" }}</b
              >
              <input
                type="search"
                class="search"
                v-model="query"
                :placeholder="pages[page] + ' durchsuchen …'"
                aria-label="Suchen"
              />
            </div>
            <div class="scroll">
              <table>
                <thead>
                  <tr>
                    <th>Nr.</th>
                    <th v-for="k in columns" :key="k">{{ labels[k] }}</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  <tr
                    v-for="row in entries"
                    :key="row.id"
                    @click="
                      page === 'customer' ? (selected = row.id) : edit(row)
                    "
                  >
                    <td>#{{ row.id }}</td>
                    <td v-for="k in columns" :key="k">
                      <span
                        :class="[isMailStatus(k) ? mailClass(row[k]) : '', { badge: k === 'status' || k === 'cycle' || (isMailStatus(k) && row[k]) }]"
                        :title="isMailStatus(k) && row[k] === 'FAILED' ? 'Versand fehlgeschlagen oder nicht eindeutig bestätigt. Bitte prüfen.' : undefined"
                        >{{ format(k, row[k]) }}</span
                      >
                    </td>
                    <td>
                      <button class="edit-row" @click.stop="edit(row)">
                        Bearbeiten ↗
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              <div v-if="!entries.length" class="empty">
                <b>{{ query ? "Keine Treffer" : "Noch keine Einträge" }}</b>
                <p>
                  {{
                    query
                      ? "Versuche einen anderen Suchbegriff."
                      : "Hier erscheinen deine gespeicherten Einträge."
                  }}
                </p>
                <button class="edit-row" @click="query ? (query = '') : edit()">
                  {{ query ? "Suche löschen" : singular[page] + " anlegen" }}
                </button>
              </div>
            </div>
          </section>
          <article
            class="detail"
            v-if="page === 'customer' && totals[selected] && selected"
          >
            <h3>{{ format("customerId", selected) }} · {{ month }}</h3>
            <p>
              Verträge
              {{ money(totals[selected].recurring + totals[selected].once) }} ·
              Kosten {{ money(totals[selected].costs) }} · Zahlungseingänge
              {{ money(totals[selected].paid) }}
            </p>
            <div v-for="(share, k) in totals[selected].shares" :key="k">
              {{ format("infrastructureId", k) }} · {{ money(share) }}
            </div>
            <div v-for="key in ['contract', 'income', 'expense']" :key="key">
              <h4>{{ pages[key] }} · alle Zeiträume</h4>
              <div
                v-for="r in db[key].filter((r) => r.customerId === selected)"
                :key="r.id"
              >
                {{ r.title }} · {{ money(r.amount * 100) }} {{ r.cycle }} ·
                {{ r.startDate }}
              </div>
            </div>
          </article>
        </template>
      </div>
      <ConfirmationToast ref="confirmation" />
      <dialog ref="modal" class="editor" aria-labelledby="editor-heading">
        <form @submit.prevent="save()">
          <div class="toolbar">
            <div>
              <small
                >{{ pages[page] }}
                {{ draft.id ? " / #" + draft.id : "" }}</small
              >
              <h3 id="editor-heading">
                {{ singular[page] }} {{ draft.id ? "bearbeiten" : "anlegen" }}
              </h3>
            </div>
            <button type="button" @click="modal?.close()">Schließen ×</button>
          </div>
          <section v-if="page === 'inquiry' && draft.id" class="inquiry-mail-detail">
            <div><small>Eingegangen</small><strong>{{ format('createdAt', draft.createdAt) }}</strong></div>
            <div><small>Interne E-Mail</small><span :class="['badge', mailClass(currentInquiry.officeMailStatus)]">{{ format('officeMailStatus', currentInquiry.officeMailStatus) }}</span></div>
            <div><small>Empfangsbestätigung</small><span :class="['badge', mailClass(currentInquiry.confirmationMailStatus)]">{{ format('confirmationMailStatus', currentInquiry.confirmationMailStatus) }}</span></div>
            <p v-if="currentInquiry.officeMailStatus === 'FAILED' || currentInquiry.confirmationMailStatus === 'FAILED'" class="wide">Die Anfrage wurde gespeichert. Bitte prüfe den E-Mail-Versand.</p>
            <p v-else-if="!currentInquiry.officeMailStatus && !currentInquiry.confirmationMailStatus" class="wide">Für diese Anfrage wurde kein automatischer Mailversand vermerkt.</p>
          </section>
          <div class="grid">
            <p class="wide tip" v-if="page === 'expense'">
              Ohne Kunden zählt diese Ausgabe zu den Agenturkosten.
            </p>
            <p class="wide tip" v-if="page === 'infrastructure'">
              Bis zur Zuordnung zu einem Kunden trägt die Agentur die Kosten.
            </p>
            <template v-for="k in fields[page]" :key="k"
              ><label
                v-if="k !== 'percent' || percentage"
                :class="{ wide: k === 'notes' }"
                >{{ labels[k] }}{{ required(k) ? " *" : "" }}
                <select v-if="choices(k)" v-model="draft[k]">
                  <option v-for="s in choices(k)" :key="s">{{ s }}</option>
                </select>
                <select
                  v-else-if="k.endsWith('Id')"
                  v-model="draft[k]"
                  :required="required(k)"
                >
                  <option v-if="!required(k)" :value="null">Agentur</option>
                  <option
                    v-for="r in k === 'customerId' ? customers : resources"
                    :key="r.id"
                    :value="r.id"
                  >
                    {{ r.company || r.title }} #{{ r.id }}
                  </option>
                </select>
                <textarea
                  v-else-if="k === 'notes'"
                  v-model="draft[k]"
                  rows="4"
                  maxlength="4000"
                  :required="required(k)"
                />
                <input
                  v-else-if="k === 'renewal'"
                  type="checkbox"
                  v-model="draft[k]"
                />
                <input
                  v-else-if="['amount', 'percent'].includes(k)"
                  v-model.number="draft[k]"
                  type="number"
                  step=".01"
                  min=".01"
                  :max="k === 'percent' ? 100 : undefined"
                  required
                />
                <input
                  v-else
                  v-model="draft[k]"
                  maxlength="255"
                  :type="
                    k.endsWith('Date')
                      ? 'date'
                      : k === 'email'
                        ? 'email'
                        : 'text'
                  "
                  :required="required(k)"
                /> </label
            ></template>
          </div>
          <div role="alert">{{ error }}</div>
          <div class="toolbar">
            <button :disabled="busy" class="pill">
              {{
                draft.id ? "Änderungen speichern" : singular[page] + " anlegen"
              }}
            </button>
            <button
              v-if="draft.id && page === 'inquiry' && !draft.customerId"
              type="button"
              :disabled="busy"
              @click="convert"
            >
              Als Kunde übernehmen
            </button>
            <button
              v-if="draft.id"
              type="button"
              :disabled="busy"
              class="danger"
              @click="save(true)"
            >
              Löschen
            </button>
          </div>
        </form>
      </dialog>
    </div>
  </div>
</template>
