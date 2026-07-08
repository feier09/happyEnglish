import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layouts/AdminLayout.vue'
import LoginView from '../views/LoginView.vue'
import SentencesView from '../views/SentencesView.vue'
import ProfileView from '../views/ProfileView.vue'
import UsersView from '../views/UsersView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: AdminLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/sentences' },
        { path: 'sentences', component: SentencesView, meta: { title: '句子管理', requiresAuth: true } },
        { path: 'users', component: UsersView, meta: { title: '用户管理', requiresAuth: true } },
        { path: 'profile', component: ProfileView, meta: { title: '个人中心', requiresAuth: true } }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const authed = !!localStorage.getItem('admin_token')
  if (to.meta.requiresAuth && !authed) return '/login'
  if (to.path === '/login' && authed) return '/sentences'
})

export default router
