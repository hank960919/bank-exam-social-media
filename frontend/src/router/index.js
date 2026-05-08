import { createRouter, createWebHistory } from 'vue-router'
import HomeView     from '../views/HomeView.vue'
import LoginView    from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/',         component: HomeView },
    { path: '/login',    component: LoginView },
    { path: '/register', component: RegisterView },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

router.beforeEach((to) => {
  const publicPaths  = ['/login', '/register']
  const loggedIn     = !!sessionStorage.getItem('userId')

  // 未登入 → 強制導向登入頁
  if (!publicPaths.includes(to.path) && !loggedIn) {
    return '/login'
  }

  // 已登入 → 不讓他再進登入或註冊頁
  if (publicPaths.includes(to.path) && loggedIn) {
    return '/'
  }
})

export default router
