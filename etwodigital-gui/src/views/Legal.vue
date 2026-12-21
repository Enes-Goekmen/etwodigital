<script setup lang="ts">
import { onUnmounted, watchEffect } from "vue";
import "../landing/font.css";
import "../landing/icons.css";
import source from "../impressum.txt?raw";

const props = defineProps<{ imprint?: boolean }>();
const lines = source.trim().split(/\r?\n/);
const originalTitle = document.title;
watchEffect(() => {
  document.title =
    (props.imprint ? "Impressum" : "Datenschutz") + " · E2 Digital";
});
onUnmounted(() => {
  document.title = originalTitle;
});
</script>

<template>
  <main class="legal">
    <header class="legal-header">
      <RouterLink to="/" class="legal-logo" aria-label="e2 Digital"><span aria-hidden="true"></span>digital</RouterLink>
      <RouterLink to="/" class="legal-back">Zur Startseite <b><i class="public-icon" data-icon="arrow-up-right" aria-hidden="true"></i></b></RouterLink>
    </header>
    <div class="legal-hero">
      <span class="legal-chip">e2 Digital · Rechtliches</span>
      <h1>{{ imprint ? "Impressum" : "Datenschutz" }}</h1>
    </div>
    <article>
      <template v-if="imprint">
        <template v-for="(line, index) in lines" :key="index">
          <h2 v-if="line.startsWith('Kontaktdaten des')">{{ line }}</h2>
          <p v-else-if="line.includes('office@etwodigital.at')">
            {{ line.split("office@")[0]
            }}<a href="mailto:office@etwodigital.at">office@etwodigital.at</a>
          </p>
          <p v-else-if="line.startsWith('Impressum:')">
            Impressum:
            <a href="https://etwodigital.at/impressum"
              >https://etwodigital.at/impressum</a
            >
          </p>
          <p
            v-else
            :class="{
              lead: index === 0,
              brand: line === 'On Demand Web Services',
            }"
          >
            {{ line }}
          </p>
        </template>
      </template>
      <template v-else>
        <h2>Wer für deine Daten verantwortlich ist</h2>
        <p>
          On Demand Web Services, Eray Öztürk, Römersthalgasse 6, 1110 Wien,
          Österreich. Bei Fragen erreichst du uns unter
          <a href="mailto:office@etwodigital.at">office@etwodigital.at</a> oder
          <a href="tel:+4369910922531">+43 699 10922531</a>.
        </p>
        <h2>Wenn du unsere Website besuchst</h2>
        <p>
          Um die Seite auszuliefern und Störungen zu erkennen, verarbeiten wir
          technische Daten wie deine IP-Adresse, den Zeitpunkt, die angeforderte
          Seite und Browserinformationen. Grundlage ist unser berechtigtes
          Interesse an einem sicheren Betrieb gemäß Art. 6 Abs. 1 lit. f DSGVO.
          Technische Daten benötigen wir für den Verbindungsaufbau und bei
          Störungen so lange, wie die Klärung des Vorfalls dauert.
        </p>
        <p>
          Die Website bindet keine Werbe- oder Analysewerkzeuge ein. Für das
          Kontaktformular und die Mitarbeiteranmeldung verwenden wir ein
          technisch notwendiges Sitzungscookie zum Schutz vor gefälschten
          Anfragen und zur Anmeldung. Die Sitzung läuft nach acht Stunden
          Inaktivität ab.
        </p>
        <h2>Wenn du uns kontaktierst</h2>
        <p>
          Wir speichern deinen Namen, deine E-Mail-Adresse und deine Nachricht
          in unserem Kundensystem, um deine Anfrage zu beantworten. Ohne diese
          Angaben können wir das Formular nicht absenden. Unternehmen,
          Telefonnummer, gewünschte Leistung und Budget sind freiwillig.
          Über unseren E-Mail-Dienst World4You senden wir dir eine automatische
          Empfangsbestätigung und benachrichtigen unser Team über deine Anfrage.
        </p>
        <p>
          Die Verarbeitung beruht auf deiner Einwilligung nach Art. 6 Abs. 1
          lit. a DSGVO. Du kannst sie jederzeit per E-Mail mit Wirkung für die
          Zukunft widerrufen. Die Verarbeitung vor deinem Widerruf bleibt
          rechtmäßig. Wenn du uns um ein Angebot bittest oder uns beauftragst,
          verarbeiten wir die dafür erforderlichen Angaben auch zur Vorbereitung
          und Durchführung des Vertrags gemäß Art. 6 Abs. 1 lit. b DSGVO.
        </p>
        <h2>Speicherung und Weitergabe</h2>
        <p>
          Auf Anfragen greifen die mit der Bearbeitung betrauten Personen zu.
          Für den technischen Betrieb nutzen wir Hosting-Dienstleister und für
          die Speicherung der Anfragen den Datenbankdienst Supabase in der
          EU-Region Irland. Wir verwenden deine Angaben nicht für automatisierte
          Entscheidungen oder Profiling.
        </p>
        <p>
          Wir löschen Anfragen, sobald ihre Bearbeitung abgeschlossen ist und
          wir die Angaben für Rückfragen oder die Abwicklung eines Auftrags
          nicht mehr benötigen. Bei einem Widerruf löschen wir die allein auf
          Grundlage der Einwilligung gespeicherten Angaben. Gesetzliche
          Aufbewahrungspflichten gemäß Art. 6 Abs. 1 lit. c DSGVO bleiben davon
          unberührt.
        </p>
        <h2>Deine Rechte</h2>
        <p>
          Du kannst Auskunft und Berichtigung verlangen. Unter den gesetzlichen
          Voraussetzungen hast du Anspruch auf Löschung, Einschränkung und
          Datenübertragbarkeit. Einer Verarbeitung aufgrund berechtigter
          Interessen kannst du aus Gründen deiner besonderen Situation
          widersprechen.
        </p>
        <p>
          Schreib uns dafür an
          <a href="mailto:office@etwodigital.at">office@etwodigital.at</a>. Du kannst dich
          außerdem bei der
          <a href="https://dsb.gv.at/">österreichischen Datenschutzbehörde</a>
          beschweren.
        </p>
      </template>
    </article>
    <footer class="legal-footer">
      <RouterLink to="/" class="legal-logo" aria-label="e2 Digital"><span aria-hidden="true"></span>digital</RouterLink>
      <div class="legal-links"><RouterLink to="/impressum">Impressum</RouterLink>
      <RouterLink to="/datenschutz">Datenschutz</RouterLink>
      <RouterLink to="/#kontakt">Kontakt</RouterLink></div>
    </footer>
  </main>
</template>

<style scoped>
.legal {
  --page: #f3f6f9;
  --ink: #12294b;
  min-height: 100vh;
  background: var(--page);
  color: var(--ink);
  font: 15px/1.55 E2LandingInter, Arial, sans-serif;
  letter-spacing: -.025em;
  color-scheme: light;
  position: relative;
  overflow: clip;
}
.legal-header {
  position: absolute;
  z-index: 1;
  gap: 8px;
  top: 17px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: min(1120px, 92%);
  padding: 8px 9px 8px 21px;
  color: white;
  background: linear-gradient(115deg,#273853a8,#192e52b8);
  backdrop-filter: blur(25px);
  border: 1px solid #ffffff38;
  border-radius: 60px;
  box-shadow: 0 8px 28px #00133b14;
}
.legal-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 25px;
  font-weight: 680;
  letter-spacing: -.065em;
  color: white;
  text-decoration: none;
}
.legal-logo span {
  display: inline-block;
  flex: none;
  width: 36px;
  aspect-ratio: 1;
  border-radius: 23%;
  background: url(/landing/asset-01.png) 22.35% 50% / 500% auto;
  box-shadow: 0 6px 22px #327cfe42;
}
.legal-back {
  display: inline-flex;
  align-items: center;
  gap: 18px;
  padding: 12px 19px;
  border-radius: 40px;
  background: #fff;
  color: #0a1a39;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
}
.legal-hero {
  padding: clamp(130px, 17vw, 220px) 5% clamp(65px, 8vw, 110px);
  text-align: center;
  color: white;
  background: radial-gradient(ellipse at 85% 4%,#42bbf8a6,transparent 58%),radial-gradient(ellipse at 20% 14%,#3e5bda,transparent 62%),linear-gradient(145deg,#04102e,#1359bb 68%,#cfe4ff);
}
.legal-chip {
  display: inline-block;
  padding: 7px 15px;
  border-radius: 40px;
  background: #ffffff19;
  border: 1px solid #ffffff46;
  color: #e8f4ff;
  font-weight: 550;
  font-size: 13px;
}
.legal h1 {
  font-size: clamp(min(11vw, 45px), 7vw, 85px);
  line-height: 1.03;
  font-weight: 580;
  letter-spacing: -.07em;
  margin: 20px 0 0;
  color: white;
}
.legal article {
  width: min(calc(100% - 32px), 900px);
  margin: clamp(32px, 5vw, 80px) auto;
  padding: clamp(24px, 5vw, 62px);
  border: 1px solid #dbe3ec;
  border-radius: 30px;
  box-shadow: 0 10px 32px #244e880a;
  background: #fff;
}
.legal h2 {
  overflow-wrap: anywhere;
  text-wrap: balance;
  font-size: clamp(23px, 3vw, 31px);
  font-weight: 550;
  letter-spacing: -.045em;
  line-height: 1.15;
  margin: 32px 0 14px;
  color: #102a51;
}
.legal article > h2:first-child { margin-top: 0; }
.legal article p {
  font-size: 16px;
  line-height: 1.7;
  color: #445f80;
  margin: 0 0 12px;
  overflow-wrap: anywhere;
}
.legal article p.lead { margin-bottom: 24px; }
.legal article p.brand { font-weight: 650; color: #102a51; }
.legal article a { color: #1f5fd6; text-decoration: underline; text-underline-offset: 3px; }
.legal-footer {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 30px;
  margin: 0;
  padding: 45px max(5%, calc((100% - 1120px)/2));
  border: none;
  background: linear-gradient(145deg,#153671,#030a1c);
  color: #e9f1ff;
}
.legal-links { display: flex; flex-wrap: wrap; gap: 24px; font-size: 14px; }
.legal-links a { display: inline-flex; align-items: center; min-height: 44px; color: #e9f1ff; text-decoration: none; }
.legal-links a:hover { color: #9fd4ff; }
.legal-back b { display: inline-grid; place-items: center; flex: none; width: 24px; height: 24px; border-radius: 50%; background: #d6e8ff; color: #1768d9; }
.legal-back b .public-icon { width: 15px; height: 15px; }
@media(max-width: 760px) {
  .legal { -webkit-text-size-adjust: 100%; text-size-adjust: 100%; }
  .legal-header { top: max(10px, env(safe-area-inset-top, 0px) + 6px); width: calc(100% - 24px); padding: 6px 7px 6px 12px; background: linear-gradient(125deg,#142c53eb,#152c50d9); }
  .legal-logo { font-size: 21px; }
  .legal-logo span { width: 31px; }
  .legal-back { font-size: 12px; padding: 7px 9px 7px 13px; gap: 7px; min-height: 42px; white-space: nowrap; background: linear-gradient(135deg,#fff,#e3f0ff); color: #0e3471; }
  .legal article { border-radius: 22px; }
  .legal-footer { padding: 32px 5%; }
}
@media (max-width: 560px) {
  .legal-footer { flex-direction: column; gap: 12px; padding: 28px 4% 20px; }
  .legal-links { justify-content: center; gap: 0 4vw; }
  .legal article { padding: 24px 5vw; margin: 22px auto; }
  .legal-back { min-height: 44px; }
}
</style>
