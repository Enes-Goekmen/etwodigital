<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
const canvas = ref<HTMLCanvasElement>();
let frame = 0;
onMounted(() => {
  const el = canvas.value!,
    ctx = el.getContext("2d")!;
  const motion = matchMedia("(prefers-reduced-motion: reduce)");
  let last = -100;
  function draw(ms: number) {
    if (!motion.matches) frame = requestAnimationFrame(draw);
    if (ms - last < 45) return;
    last = ms;
    const t = ms * 0.00036;
    ctx.clearRect(0, 0, 1200, 940);
    ctx.globalCompositeOperation = "lighter";
    for (let i = 0; i < 270; i++) {
      const u = i / 269,
        s = Math.sin(t + u * 3);
      const g = ctx.createLinearGradient(80, 740, 1120, 220);
      g.addColorStop(0, "#1c29ff00");
      g.addColorStop(0.29, "#253eff85");
      g.addColorStop(0.6, "#148bffb5");
      g.addColorStop(0.82, "#45eaffcc");
      g.addColorStop(1, "#1564ff35");
      ctx.strokeStyle = g;
      ctx.lineWidth = i % 8 === 0 ? 1.8 : 0.72;
      ctx.globalAlpha = 0.35 + 0.26 * Math.cos(12 * u + t);
      ctx.beginPath();
      ctx.moveTo(-20, 790 + u * 130);
      ctx.bezierCurveTo(
        450,
        840 - 530 * u + 30 * s,
        430,
        45 + 780 * u,
        755 + 90 * s,
        180 + 470 * u,
      );
      ctx.bezierCurveTo(
        970 + 330 * u,
        300 + 850 * u,
        520 + 550 * u,
        830 - 810 * u + 45 * s,
        1270,
        420 - 400 * u,
      );
      ctx.stroke();
    }
  }
  draw(0);
});
onUnmounted(() => cancelAnimationFrame(frame));
</script>
<template>
  <canvas ref="canvas" width="1200" height="940" aria-hidden="true" />
</template>
