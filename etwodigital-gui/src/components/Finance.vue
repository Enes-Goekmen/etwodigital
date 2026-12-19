<script setup lang="ts">
import { computed, ref } from "vue";
import { annualReport } from "../services/finance";
import { money, type Row } from "../services/models";

const props = defineProps<{ db: Record<string, Row[]>; year: number }>();
const report = computed(() => annualReport(props.db, props.year));
const expanded = ref(new Set<number>());
const hovered = ref<number | null>(null);
const active = computed(() =>
  hovered.value === null ? null : report.value.months[hovered.value],
);
const series = [
  { key: "income", label: "Einnahmen", color: "#5ce1b9" },
  { key: "expense", label: "Ausgaben", color: "#ff889a" },
  { key: "balance", label: "Gewinn / Verlust", color: "#69aaff" },
] as const;
const signed = (v: number) => (v > 0 ? "+" : "") + money(v);
const scale = computed(() => {
  const values = report.value.months.flatMap((m) => [
    m.income,
    m.expense,
    m.balance,
  ]);
  const peak = Math.max(100, ...values);
  const unit = 10 ** Math.floor(Math.log10(peak / 4));
  const step = Math.ceil(peak / 4 / unit) * unit;
  const low = Math.floor(Math.min(0, ...values) / step);
  const high = Math.ceil(peak / step);
  const ticks = Array.from(
    { length: high - low + 1 },
    (_, i) => (high - i) * step,
  );
  return {
    ticks,
    y: (n: number) => 16 + (190 * (high - n / step)) / (high - low),
  };
});
const x = (i: number) => 45 + 90 * i;
const points = computed(() =>
  report.value.months
    .map((m, i) => x(i) + "," + scale.value.y(m.balance))
    .join(" "),
);
function toggle(i: number) {
  if (expanded.value.has(i)) expanded.value.delete(i);
  else expanded.value.add(i);
}
function reveal(i: number) {
  expanded.value.add(i);
  document.getElementById("month-" + i)?.scrollIntoView({ block: "center" });
}
</script>

<template>
  <div class="finance">
    <div class="summary">
      <article
        v-for="s in series"
        :key="s.key"
        class="panel metric"
        :style="{ '--accent': s.color }"
      >
        <div><i />{{ s.label }}</div>
        <strong :class="{ loss: report[s.key] < 0 }">{{
          s.key === "balance" ? signed(report.balance) : money(report[s.key])
        }}</strong>
      </article>
    </div>
    <section class="panel chart">
      <div class="panel-title">
        <h3>Jahresverlauf</h3>
        <div class="legend">
          <span
            v-for="s in series"
            :key="s.key"
            :style="{ '--accent': s.color }"
            ><i />{{ s.label }}</span
          >
        </div>
      </div>
      <div class="plot">
        <div class="axis">
          <span
            v-for="v in scale.ticks"
            :key="v"
            :style="{ top: scale.y(v) + 'px' }"
            >{{ (v / 100).toLocaleString("de-AT") }} €</span
          >
        </div>
        <div class="graph" @mouseleave="hovered = null">
          <svg
            viewBox="0 0 1080 220"
            preserveAspectRatio="none"
            aria-hidden="true"
          >
            <line
              v-for="v in scale.ticks"
              :key="v"
              x1="0"
              x2="1080"
              :y1="scale.y(v)"
              :y2="scale.y(v)"
              :stroke="v ? '#24354d' : '#51637d'"
            />
            <g v-for="(m, i) in report.months" :key="m.name">
              <rect
                :x="x(i) - 22"
                :y="scale.y(m.income)"
                width="19"
                :height="scale.y(0) - scale.y(m.income)"
                rx="4"
                fill="#5ce1b9"
              />
              <rect
                :x="x(i) + 3"
                :y="scale.y(m.expense)"
                width="19"
                :height="scale.y(0) - scale.y(m.expense)"
                rx="4"
                fill="#ff889a"
              />
            </g>
            <polyline
              :points="points"
              fill="none"
              stroke="#69aaff"
              stroke-width="2.5"
              vector-effect="non-scaling-stroke"
            />
          </svg>
          <button
            v-for="(m, i) in report.months"
            :key="m.name"
            :aria-label="m.name + ' anzeigen'"
            @mouseenter="hovered = i"
            @focus="hovered = i"
            @blur="hovered = null"
            @click="reveal(i)"
          >
            <span class="dot" :style="{ top: scale.y(m.balance) + 'px' }"></span
            >{{ m.name.slice(0, 3) }}
          </button>
          <div
            class="tip"
            v-if="active && hovered !== null"
            :style="
              hovered < 6
                ? { left: (hovered * 100) / 12 + '%' }
                : { right: ((11 - hovered) * 100) / 12 + '%' }
            "
          >
            <b>{{ active.name }}</b>
            <div v-for="s in series" :key="s.key">
              <span>{{ s.label }}</span
              ><b :style="{ color: s.color }">{{ money(active[s.key]) }}</b>
            </div>
          </div>
        </div>
      </div>
      <p>
        Erfasst sind Zahlungseingänge, Ausgaben und Infrastruktur jeweils einmal
        am eingetragenen Datum. Bei Abos zählt nur der Beginn. Weitere
        Abbuchungen sind nur enthalten, wenn sie einzeln erfasst wurden.
      </p>
    </section>
    <section class="panel ledger">
      <div class="panel-title">
        <h3>Monatsübersicht</h3>
        <span>{{ year }}</span>
      </div>
      <div class="scroll">
        <table class="numbers">
          <thead>
            <tr>
              <th>Monat</th>
              <th>Einnahmen</th>
              <th>Ausgaben</th>
              <th>Gewinn / Verlust</th>
            </tr>
          </thead>
          <tbody v-for="(m, i) in report.months" :key="m.name">
            <tr
              :id="'month-' + i"
              class="month"
              :class="{ opened: expanded.has(i) }"
              @click="toggle(i)"
            >
              <td>
                <button :aria-expanded="expanded.has(i)">
                  <span aria-hidden="true">›</span>{{ m.name }}
                </button>
              </td>
              <td>{{ money(m.income) }}</td>
              <td>{{ money(m.expense) }}</td>
              <td :class="{ loss: m.balance < 0, gain: m.balance > 0 }">
                {{ signed(m.balance) }}
              </td>
            </tr>
            <tr v-if="expanded.has(i)" class="details">
              <td colspan="4">
                <div v-if="!m.entries.length" class="empty">
                  Keine Buchungen im {{ m.name }} {{ year }}.
                </div>
                <table v-else>
                  <thead>
                    <tr>
                      <th>Datum</th>
                      <th>Beschreibung</th>
                      <th>Kunde</th>
                      <th>Betrag</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(entry, j) in m.entries" :key="j">
                      <td>{{ entry.date.split("-").reverse().join(".") }}</td>
                      <td>
                        {{ entry.title }}<small>{{ entry.source }}</small>
                      </td>
                      <td>{{ entry.customer }}</td>
                      <td :class="entry.cents < 0 ? 'loss' : 'gain'">
                        {{ signed(entry.cents) }}
                      </td>
                    </tr>
                  </tbody>
                </table>
              </td>
            </tr>
          </tbody>
          <tfoot>
            <tr>
              <th>Gesamt {{ year }}</th>
              <th>{{ money(report.income) }}</th>
              <th>{{ money(report.expense) }}</th>
              <th>{{ signed(report.balance) }}</th>
            </tr>
          </tfoot>
        </table>
      </div>
    </section>
  </div>
</template>

<style>
.year-switch {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #293c57;
  border-radius: 12px;
  background: #101e32;
}
.year-switch button {
  font-size: 23px;
  padding: 3px 15px;
}
</style>
<style scoped>
.metric {
  position: relative;
}
.metric:after {
  content: "";
  position: absolute;
  inset: 0;
  background: radial-gradient(
    circle at 100% 0%,
    var(--accent),
    transparent 65%
  );
  opacity: 0.12;
  pointer-events: none;
}
.metric div,
.legend,
.legend span {
  display: flex;
  align-items: center;
  gap: 9px;
}
.finance i {
  display: inline-block;
  background: var(--accent);
  box-shadow: none;
  width: 9px;
  height: 9px;
}
.metric strong.loss {
  color: #ff889a;
}
.legend {
  gap: 16px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #bfcee5;
}
.legend span:last-child i {
  border-radius: 1px;
  width: 16px;
  height: 3px;
}
.plot {
  display: flex;
  padding: 0 20px;
  overflow-x: auto;
  color: #9eb2d0;
  font-size: 12px;
}
.axis {
  min-width: 72px;
  position: relative;
}
.axis span {
  position: absolute;
  transform: translateY(-50%);
  white-space: nowrap;
}
.graph {
  position: relative;
  display: flex;
  flex: 1;
  min-width: 550px;
  height: 246px;
}
svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 220px;
}
.graph button {
  position: relative;
  flex: 1;
  display: flex;
  align-items: end;
  justify-content: center;
  padding: 0 0 6px;
}
.graph button:hover,
.graph button:focus-visible {
  background: #ffffff09;
  color: white;
}
.dot {
  position: absolute;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #79b8ff;
  border: 2px solid #122849;
  transform: translateY(-50%);
}
.tip {
  position: absolute;
  top: 24px;
  padding: 14px;
  min-width: 226px;
  background: #07101ff5;
  border: 1px solid #365173;
  border-radius: 12px;
  pointer-events: none;
  color: white;
  box-shadow: 0 8px 26px #0005;
}
.tip div {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-top: 6px;
}
.chart p {
  padding: 16px 22px;
  font-size: 13px;
  border-top: 1px solid #23324a;
  margin-top: 10px;
}
.ledger {
  margin-top: 20px;
}
.month td {
  border-top: 1px solid #22314a;
}
.month button {
  padding: 0;
  font-weight: 600;
}
.month button span {
  display: inline-block;
  margin-right: 14px;
  color: #77b7ff;
  font-size: 19px;
  transition: transform 0.15s;
}
.month.opened button span {
  transform: rotate(90deg);
}
.month.opened,
.month:hover {
  background: #172a46;
  cursor: pointer;
}
.details > td {
  padding: 0 !important;
  background: #091425;
}
.details td:not(:last-child),
.details th:not(:last-child) {
  text-align: left;
  white-space: normal;
  overflow-wrap: anywhere;
}
.details table {
  font-size: 14px;
}
.ledger tfoot th {
  font-size: 15px;
  color: #fff;
  font-weight: 600;
}
@media (max-width: 650px) {
  .plot {
    padding: 0 10px;
  }
  .axis {
    position: sticky;
    left: 0;
    background: #101c30;
    z-index: 1;
    min-width: 60px;
  }
  .ledger td,
  .ledger th {
    padding: 12px 9px !important;
    font-size: 13px;
  }
  .ledger .details > td {
    padding: 0 !important;
  }
}
</style>
