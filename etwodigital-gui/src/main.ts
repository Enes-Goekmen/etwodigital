import { createApp } from "vue";
import { createPinia } from "pinia";
import { createRouter, createWebHistory, RouterView } from "vue-router";
import Home from "./views/Home.vue";
import "./styles/main.css";
const crm = () => import("./views/Crm.vue");
const legal = () => import("./views/Legal.vue");
createApp(RouterView)
  .use(createPinia())
  .use(
    createRouter({
      history: createWebHistory(),
      routes: [
        { path: "/", component: Home },
        { path: "/impressum", component: legal, props: { imprint: true } },
        { path: "/datenschutz", component: legal },
        { path: "/login", component: crm },
        { path: "/admin/:page?", component: crm },
      ],
      scrollBehavior: (to) => (to.hash ? { el: to.hash } : { top: 0 }),
    }),
  )
  .mount("#app");
