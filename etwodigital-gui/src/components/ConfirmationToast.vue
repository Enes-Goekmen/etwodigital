<script setup lang="ts">
import { nextTick, onUnmounted, ref } from "vue";

type Confirmation = {
  title: string;
  message: string;
  confirmLabel?: string;
  destructive?: boolean;
};

const dialog = ref<HTMLDialogElement>();
const cancelButton = ref<HTMLButtonElement>();
const options = ref<Confirmation>({ title: "", message: "" });
let pending: ((accepted: boolean) => void) | undefined;

function ask(request: Confirmation): Promise<boolean> {
  if (!dialog.value || pending) return Promise.resolve(false);
  options.value = request;
  return new Promise((resolve) => {
    pending = resolve;
    nextTick(() => {
      if (pending !== resolve) return;
      try {
        dialog.value?.showModal();
        cancelButton.value?.focus({ preventScroll: true });
      } catch {
        settle(false);
      }
    });
  });
}

function settle(accepted: boolean) {
  const resolve = pending;
  pending = undefined;
  if (dialog.value?.open) dialog.value.close();
  resolve?.(accepted);
}

function dismiss() {
  settle(false);
}

onUnmounted(dismiss);
defineExpose({ ask, dismiss });
</script>

<template>
  <Teleport to="body">
    <dialog
      ref="dialog"
      class="confirmation-toast"
      role="alertdialog"
      aria-modal="true"
      aria-labelledby="confirmation-toast-title"
      aria-describedby="confirmation-toast-message"
      @cancel.prevent="dismiss"
      @close="!dialog?.open && dismiss()"
    >
      <div class="confirmation-body">
        <span class="confirmation-symbol" :class="{ destructive: options.destructive }" aria-hidden="true">!</span>
        <div class="confirmation-copy">
          <h3 id="confirmation-toast-title">{{ options.title }}</h3>
          <p id="confirmation-toast-message">{{ options.message }}</p>
        </div>
      </div>
      <div class="confirmation-actions">
        <button ref="cancelButton" type="button" class="confirmation-cancel" @click="dismiss">Abbrechen</button>
        <button type="button" class="confirmation-accept" :class="{ destructive: options.destructive }" @click="settle(true)">
          {{ options.confirmLabel || "Bestätigen" }}
        </button>
      </div>
    </dialog>
  </Teleport>
</template>

<style scoped>
.confirmation-toast {
  position: fixed;
  inset: auto max(20px, env(safe-area-inset-right)) max(20px, env(safe-area-inset-bottom)) auto;
  width: min(440px, calc(100vw - 40px));
  max-width: none;
  height: auto;
  margin: 0;
  padding: 22px;
  border: 1px solid #3a4b67;
  border-radius: 16px;
  background: #111d30;
  color: #e7f0ff;
  box-shadow: 0 16px 50px #01061399;
}
.confirmation-toast[open] {
  animation: confirmation-appear 160ms ease-out;
}
.confirmation-toast::backdrop {
  background: #02081566;
}
.confirmation-body {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}
.confirmation-symbol {
  display: grid;
  place-items: center;
  flex: 0 0 38px;
  height: 38px;
  border-radius: 12px;
  background: #203d67;
  color: #a9d2ff;
  font-size: 19px;
  font-weight: 700;
}
.confirmation-symbol.destructive {
  background: #482b37;
  color: #ffb7c1;
}
.confirmation-copy { min-width: 0; }
.confirmation-copy h3 {
  margin: 0 0 6px;
  font-size: 19px;
  font-weight: 650;
  letter-spacing: -0.02em;
  line-height: 1.3;
}
.confirmation-copy p {
  margin: 0;
  color: #b6c4da;
  line-height: 1.55;
  font-size: 14px;
  overflow-wrap: anywhere;
}
.confirmation-actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}
.confirmation-actions button {
  min-height: 42px;
  padding: 10px 15px;
  border: 1px solid transparent;
  border-radius: 9px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}
.confirmation-actions button:focus-visible {
  outline: 2px solid #91c8ff;
  outline-offset: 3px;
}
.confirmation-actions .confirmation-cancel {
  border-color: #3a4c67;
  background: #1b2a40;
  color: #d7e4f7;
}
.confirmation-actions .confirmation-cancel:hover { background: #293d59; }
.confirmation-actions .confirmation-accept { background: #2458d7; }
.confirmation-actions .confirmation-accept:hover { background: #3069ed; }
.confirmation-actions .confirmation-accept.destructive { background: #b52e47; }
.confirmation-actions .confirmation-accept.destructive:hover { background: #cf3c56; }
@keyframes confirmation-appear {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
@media (max-width: 480px) {
  .confirmation-toast {
    inset: auto max(12px, env(safe-area-inset-right)) max(12px, env(safe-area-inset-bottom)) auto;
    width: calc(100vw - 24px);
    padding: 18px;
  }
  .confirmation-actions button { flex: 1; }
}
@media (prefers-reduced-motion: reduce) {
  .confirmation-toast[open] { animation: none; }
}
</style>
