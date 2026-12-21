<script setup lang="ts">
import { onMounted, onBeforeUnmount, ref } from "vue";
import { useSession } from "../services/api";
import { mountLanding } from "../landing/interactions.js";
import markup from "../landing/markup.html?raw";
import stylesheet from "../landing/site.css?raw";
import icons from "../landing/icons.css?raw";
import "../landing/font.css";

const host = ref<HTMLDivElement>();
const api = useSession();
let dispose: (() => void) | undefined;
let oldTitle = "";
let oldScrollPadding = "";

onMounted(() => {
  if (!host.value) return;
  oldTitle = document.title;
  oldScrollPadding = document.documentElement.style.scrollPaddingTop;
  document.title = "e2 Digital – Digitalagentur aus Wien";
  document.documentElement.style.scrollPaddingTop = "86px";
  // The reference has many global selectors. A shadow root prevents them from
  // changing the employee CRM and protects the design from the CRM's styles.
  const shadow = host.value.attachShadow({ mode: "open" });
  const style = document.createElement("style");
  style.textContent = icons + "\n" + stylesheet;
  const page = document.createElement("div");
  page.className = "landing-document";
  page.innerHTML = markup;
  shadow.append(style, page);
  dispose = mountLanding(page, (data) => api.api("contact", "POST", data));
});

onBeforeUnmount(() => {
  dispose?.();
  document.title = oldTitle;
  document.documentElement.style.scrollPaddingTop = oldScrollPadding;
});
</script>

<template>
  <div ref="host" class="public-home"></div>
</template>

<style scoped>
.public-home { display: block; min-height: 100vh; color-scheme: light; }
</style>
