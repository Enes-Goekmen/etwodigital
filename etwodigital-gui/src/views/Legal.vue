<script setup lang="ts">
import { onUnmounted, watchEffect } from "vue";
import Logo from "../components/Logo.vue";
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
    <header class="wrap">
      <Logo /><RouterLink to="/">← Zur Startseite</RouterLink>
    </header>
    <article>
      <small>E2 DIGITAL</small>
      <h1>{{ imprint ? "Impressum" : "Datenschutz" }}</h1>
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
    <footer class="wrap">
      <Logo /><RouterLink to="/impressum">Impressum</RouterLink
      ><RouterLink to="/datenschutz">Datenschutz</RouterLink
      ><RouterLink to="/#kontakt">Kontakt</RouterLink>
    </footer>
  </main>
</template>

<style scoped>
.legal {
  background:
    radial-gradient(ellipse at 86% 0%, #123360, transparent 36%), #050914;
}
article {
  width: min(88%, 760px);
  margin: clamp(36px, 7vw, 100px) auto;
}
h1 {
  font-size: clamp(40px, 7vw, 84px);
  margin: 14px 0 42px;
}
h2 {
  font-size: clamp(22px, 3vw, 30px);
  letter-spacing: -0.03em;
  line-height: 1.2;
  margin: 38px 0 14px;
}
p {
  font-size: 17px;
  color: #c2cee0;
  overflow-wrap: anywhere;
}
.lead {
  margin-bottom: 28px;
}
.brand {
  font-weight: 600;
  color: white;
  margin-top: 18px;
}
p a {
  color: #7edaff;
  text-decoration: underline;
  text-underline-offset: 4px;
}
header a {
  font-size: 14px;
}
</style>
