<script setup lang="ts">
import { ref } from "vue";
import { useSession } from "../services/api";

const session = useSession();
const profile = defineModel<{ firstName: string; lastName: string }>({
  required: true,
});
const dialog = ref<HTMLDialogElement>();
const error = ref("");
const saving = ref(false);
const password = ref("");
const formVersion = ref(0);

function open() {
  error.value = "";
  password.value = "";
  dialog.value?.showModal();
}

async function save(event: Event) {
  const form = event.target as HTMLFormElement;
  const data = Object.fromEntries(new FormData(form));
  if (data.newPassword !== data.confirmPassword) {
    error.value = "Die neuen Passwörter stimmen nicht überein.";
    return;
  }
  saving.value = true;
  error.value = "";
  try {
    delete data.confirmPassword;
    profile.value = await session.api("profile", "PUT", data);
    dialog.value?.close();
  } catch (e) {
    error.value = e instanceof Error ? e.message : "Speichern fehlgeschlagen.";
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <button
    class="settings"
    aria-label="Profileinstellungen"
    title="Profileinstellungen"
    @click="open"
  >
    {{ session.user }} <span aria-hidden="true">⚙</span>
  </button>
  <Teleport to="body">
    <dialog
      ref="dialog"
      aria-labelledby="profile-title"
      @close="
        password = '';
        formVersion++;
      "
    >
      <form :key="formVersion" @submit.prevent="save">
        <div class="toolbar">
          <h3 id="profile-title">Mein Profil</h3>
          <button type="button" aria-label="Schließen" @click="dialog?.close()">
            ✕
          </button>
        </div>
        <div class="grid">
          <label
            >Vorname<input
              name="firstName"
              :value="profile.firstName"
              autocomplete="given-name"
              required
              maxlength="100"
          /></label>
          <label
            >Nachname<input
              name="lastName"
              :value="profile.lastName"
              autocomplete="family-name"
              required
              maxlength="100"
          /></label>
          <p class="wide">Passwort ändern · optional</p>
          <label class="wide"
            >Aktuelles Passwort<input
              type="password"
              name="currentPassword"
              autocomplete="current-password"
              :required="!!password"
          /></label>
          <label
            >Neues Passwort<input
              type="password"
              name="newPassword"
              v-model="password"
              autocomplete="new-password"
              minlength="12"
              maxlength="72"
              placeholder="Mindestens 12 Zeichen"
          /></label>
          <label
            >Passwort wiederholen<input
              type="password"
              name="confirmPassword"
              autocomplete="new-password"
              :required="!!password"
          /></label>
          <div v-if="error" class="wide" role="alert">{{ error }}</div>
        </div>
        <button class="pill" :disabled="saving">Änderungen speichern</button>
      </form>
    </dialog>
  </Teleport>
</template>

<style scoped>
.settings {
  display: flex;
  align-items: center;
  gap: 12px;
  justify-content: space-between;
}
.settings span {
  font-size: 22px;
  color: #74c9ff;
}
.settings:hover {
  background: #152a50;
}
</style>
