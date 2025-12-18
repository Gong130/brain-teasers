import { createRouter, createWebHistory } from 'vue-router'
import StartPage from '../views/StartPage.vue'
import ChatPage from '../views/ChatPage.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'start', component: StartPage },
    { path: '/chat/:roomId', name: 'chat', component: ChatPage, props: true },
  ],
})
