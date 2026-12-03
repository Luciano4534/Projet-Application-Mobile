import { createRouter, createWebHistory } from '@ionic/vue-router';
import type { RouteRecordRaw, NavigationGuardNext, RouteLocationNormalized } from 'vue-router';
import { auth, firebaseConfigured } from '@/services/firebase';
import { onAuthStateChanged } from 'firebase/auth';

import LoginView from '@/views/auth/LoginView.vue';
import RegisterView from '@/views/auth/RegisterView.vue';
import TabsView from '@/views/TabsView.vue';
import DashboardView from '@/views/dashboard/DashboardView.vue';
import ExpenseListView from '@/views/expenses/ExpenseListView.vue';
import AddExpenseView from '@/views/expenses/AddExpenseView.vue';
import ExpenseDetailView from '@/views/expenses/ExpenseDetailView.vue';
import ReceiptView from '@/views/expenses/ReceiptView.vue';
import BudgetView from '@/views/budget/BudgetView.vue';
import ProfileView from '@/views/profile/ProfileView.vue';

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/tabs/dashboard' },
  { path: '/login', name: 'Login', component: LoginView, meta: { public: true } },
  { path: '/register', name: 'Register', component: RegisterView, meta: { public: true } },
  {
    path: '/tabs/',
    component: TabsView,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/tabs/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: DashboardView },
      { path: 'history', name: 'History', component: ExpenseListView },
      { path: 'add', name: 'AddExpense', component: AddExpenseView },
      { path: 'budget', name: 'Budget', component: BudgetView },
      { path: 'profile', name: 'Profile', component: ProfileView },
      { path: 'expense/:id', name: 'ExpenseDetail', component: ExpenseDetailView },
      { path: 'receipt/:id', name: 'Receipt', component: ReceiptView }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

const getCurrentUser = () =>
  new Promise((resolve) => {
    const unsub = onAuthStateChanged(auth, (u) => { unsub(); resolve(u); });
  });

router.beforeEach(async (to: RouteLocationNormalized, _from: RouteLocationNormalized, next: NavigationGuardNext) => {
  if (!firebaseConfigured) return next();
  const user = await getCurrentUser();
  if (to.meta.requiresAuth && !user) return next('/login');
  if (to.meta.public && user) return next('/tabs/dashboard');
  next();
});

export default router;
