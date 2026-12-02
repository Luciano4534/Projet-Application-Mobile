import { ref, readonly } from 'vue';
import type { User } from 'firebase/auth';
import { authService } from '@/services/authService';
import type { UserProfile } from '@/models/User';

const currentUser = ref<User | null>(null);
const profile = ref<UserProfile | null>(null);
const loading = ref(true);
let initialized = false;

export function useAuth() {
  const init = () => {
    if (initialized) return;
    initialized = true;
    authService.onAuthStateChanged(async (u) => {
      currentUser.value = u;
      profile.value = u ? await authService.getProfile(u.uid) : null;
      loading.value = false;
    });
  };

  const refreshProfile = async () => {
    if (currentUser.value) profile.value = await authService.getProfile(currentUser.value.uid);
  };

  return {
    currentUser: readonly(currentUser),
    profile: readonly(profile),
    loading: readonly(loading),
    init,
    refreshProfile,
    register: authService.register,
    login: authService.login,
    logout: authService.logout,
    mapError: authService.mapError,
    updateBudget: authService.updateBudget
  };
}
