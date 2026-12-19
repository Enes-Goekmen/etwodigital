<template>
  <RouterLink to="/" class="logo" aria-label="E2 Digital">
    <img class="icon" src="/logo.png" alt="" />
    <img class="word" src="/logo.png" alt="E2 Digital" />
  </RouterLink>
</template>
<style scoped>
.logo {
  display: block;
  width: 143px;
  aspect-ratio: 3.13;
  position: relative;
  overflow: hidden;
  mix-blend-mode: screen;
}
img {
  position: absolute;
  width: 160%;
  left: -24%;
  top: -200%;
}
.icon {
  clip-path: inset(40% 65% 40% 15% round 4.5%);
}
.word {
  clip-path: inset(43% 22% 42% 37%);
  filter: grayscale(1) contrast(350%);
}
@media (max-width: 850px) {
  .logo {
    width: 112px;
  }
}
</style>
