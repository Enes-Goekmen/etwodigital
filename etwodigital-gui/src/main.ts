import { createApp } from "vue";
import { createPinia } from "pinia";
import { createRouter, createWebHistory, RouterView } from "vue-router";
import "./styles/main.css";
const home = () => import("./views/Home.vue");
const crm = () => import("./views/Crm.vue");
const legal = () => import("./views/Legal.vue");
createApp(RouterView)
  .use(createPinia())
  .use(
    createRouter({
      history: createWebHistory(),
      routes: [
        { path: "/", component: home },
        { path: "/impressum", component: legal, props: { imprint: true } },
        { path: "/datenschutz", component: legal },
        { path: "/login", component: crm },
        { path: "/admin/:page?", component: crm },
      ],
      // The public page handles its own anchor links inside its shadow root.
      scrollBehavior: (to) =>
        to.path === "/" && to.hash ? false : to.hash ? { el: to.hash } : { top: 0 },
    }),
  )
  .mount("#app");
