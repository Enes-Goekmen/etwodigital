<script setup lang="ts">
import { ref } from "vue";
import Logo from "../components/Logo.vue";
import Wave from "../components/Wave.vue";
import { useSession } from "../services/api";
const services = [
  [
    "Webdesign & Entwicklung",
    "Von der ersten Skizze bis zum schnellen Onlineshop. Wir gestalten Websites, auf denen sich deine Kunden sofort zurechtfinden.",
  ],
  [
    "Software & Apps",
    "Wir entwickeln individuelle Anwendungen für deine Abläufe, vom Buchungssystem bis zum Kundenportal.",
  ],
  [
    "Videografie",
    "Wir planen, drehen und schneiden Imagefilme, kurze Produktvideos und Reels für deine Marke.",
  ],
  [
    "Social Media Marketing",
    "Wir übernehmen Redaktionsplanung, Content und Kampagnen und schauen gemeinsam mit dir auf die Ergebnisse.",
  ],
  [
    "Branding & Design",
    "Wir geben deinem Unternehmen mit Logo, Farbwelt und Typografie einen eigenen Auftritt.",
  ],
  [
    "SEO, Hosting & Wartung",
    "Wir kümmern uns um Sichtbarkeit, Ladezeiten, Updates und den laufenden Betrieb.",
  ],
];
const api = useSession(),
  busy = ref(false),
  message = ref(""),
  submitted = ref(false),
  menu = ref(false);
async function submit(e: Event) {
  const form = e.target as HTMLFormElement;
  if (busy.value) return;
  busy.value = true;
  submitted.value = false;
  message.value = "";
  try {
    const data = new FormData(form);
    const receipt = await api.api("contact", "POST", {
      ...Object.fromEntries(data),
      consent: data.get("consent") === "on",
    });
    form.reset();
    submitted.value = true;
    message.value = `Danke! Deine Anfrage #${receipt.id} ist bei uns angekommen. Wir melden uns persönlich bei dir.`;
  } catch (e) {
    message.value =
      e instanceof Error && e.message.startsWith("Zu viele Anfragen")
        ? e.message
        : "Senden fehlgeschlagen. Bitte prüfe deine Angaben und versuche es erneut.";
  } finally {
    busy.value = false;
  }
}
</script>
<template>
  <main class="home">
    <div class="intro">
      <Wave />
      <header class="wrap">
        <Logo />
        <nav :class="{ open: menu }" @click="menu = false">
          <a href="#leistungen">Leistungen</a><a href="#agentur">Über uns</a
          ><a href="#ablauf">Ablauf</a><a href="#kontakt">Kontakt</a>
        </nav>
        <a class="pill glass" href="#kontakt">Projekt starten <span>↗</span></a
        ><button class="toggle" aria-label="Menü" @click="menu = !menu">
          ☰
        </button>
      </header>
      <div class="hero wrap">
        <small><i /> Freie Kapazitäten für neue Projekte</small>
        <h1>Wir bauen<br /><em>Marken auf.</em></h1>
        <p>
          Wir sind E2 Digital, deine Digitalagentur aus Wien. Wir gestalten
          Marken, entwickeln Websites und Software und produzieren Videos, die
          im Gedächtnis bleiben.
        </p>
        <div class="actions">
          <a class="pill" href="#kontakt">Projekt starten <span>↗</span></a
          ><a href="#leistungen">Unsere Leistungen <span>↓</span></a>
        </div>
      </div>
      <div class="wrap rail">
        <a href="#leistungen">↓ &nbsp; SCROLLEN</a
        ><b>DESIGN &nbsp; / &nbsp; DEVELOPMENT &nbsp; / &nbsp; CONTENT</b>
      </div>
    </div>
    <section class="wrap" id="leistungen">
      <small>01 &nbsp; Leistungen</small>
      <h2>Was wir machen.</h2>
      <details v-for="([title, text], i) in services" :key="title">
        <summary>
          <sup>0{{ i + 1 }}</sup
          >{{ title }}
        </summary>
        <p>{{ text }}</p>
      </details>
    </section>
    <section class="wrap split" id="agentur">
      <div>
        <small>02 &nbsp; Über uns</small>
        <h2>Wir sind<br />E2 Digital.</h2>
        <p>
          Bei uns arbeiten Strategie, Design, Entwicklung und Produktion von
          Anfang an zusammen. Wir planen mit dir, wie aus dem ersten Kontakt auf
          Social Media eine Anfrage auf deiner Website wird. Nach dem Launch
          schauen wir gemeinsam, was funktioniert und wo wir nachbessern können.
        </p>
      </div>
      <img src="/logo.png" alt="E2 Digital" />
    </section>
    <section class="wrap" id="ablauf">
      <small>03 &nbsp; Zusammenarbeit</small>
      <h2>So läuft dein Projekt.</h2>
      <div class="steps">
        <article
          v-for="([title, text], i) in [
            [
              'Kennenlernen',
              'Im kostenlosen Erstgespräch klären wir Ziele, Budget und Zeitplan.',
            ],
            [
              'Umsetzen',
              'Du bekommst ein konkretes Angebot und siehst früh erste Entwürfe. Dein Feedback fließt direkt ein.',
            ],
            [
              'Veröffentlichen',
              'Nach dem letzten Check gehen wir live. Auf Wunsch übernehmen wir die laufende Betreuung.',
            ],
          ]"
          :key="title"
        >
          <sup>0{{ i + 1 }}</sup>
          <h3>{{ title }}</h3>
          <p>{{ text }}</p>
        </article>
      </div>
    </section>
    <section class="wrap split" id="kontakt">
      <div>
        <small>04 &nbsp; Kontakt</small>
        <h2>Was hast<br />du <em>vor?</em></h2>
      </div>
      <form @submit.prevent="submit" class="grid">
        <div hidden aria-hidden="true"><label>Website<input name="websiteUrl" tabindex="-1" autocomplete="off" maxlength="255" /></label></div>
        <label
          >Name *<input
            name="contact"
            required
            maxlength="255"
            autocomplete="name"
        /></label>
        <label>Unternehmen<input name="company" maxlength="255" /></label>
        <label
          >E-Mail *<input type="email" name="email" required maxlength="255"
        /></label>
        <label>Telefon<input name="phone" type="tel" maxlength="255" /></label>
        <label
          >Leistung<select name="interests">
            <option>Offen</option>
            <option v-for="s in services" :key="s[0]">{{ s[0] }}</option>
          </select></label
        >
        <label>Budget<input name="budget" maxlength="255" /></label>
        <label class="wide"
          >Deine Nachricht *<textarea
            rows="4"
            name="notes"
            required
            maxlength="4000"
          />
        </label>
        <label class="wide"
          ><input type="checkbox" name="consent" required /> Ich bin mit der Speicherung meiner
          Angaben zur Bearbeitung der Anfrage einverstanden.
          <RouterLink
            class="privacy-link"
            to="/datenschutz"
            target="_blank"
            rel="noopener"
            >Datenschutzerklärung</RouterLink
          ></label
        >
        <button :disabled="busy" class="pill wide">Anfrage senden ↗</button>
        <div v-if="message" class="wide contact-feedback" :class="{ 'contact-success': submitted }" :role="submitted ? 'status' : 'alert'">{{ message }}</div>
      </form>
    </section>
    <footer class="wrap">
      <Logo /><a href="#kontakt">Kontakt</a>
      <RouterLink to="/impressum">Impressum</RouterLink>
      <RouterLink to="/datenschutz">Datenschutz</RouterLink>
      <RouterLink to="/login">Mitarbeiter-Login ↗</RouterLink>
    </footer>
  </main>
</template>
