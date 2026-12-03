<template>
  <ion-page>
    <ion-content class="ion-padding">
      <div class="auth-wrap">
        <img src="/logo.svg" class="brand-logo" alt="KAJIO" />
        <h1>KAJIO</h1>
        <p>Connectez-vous pour gérer vos dépenses</p>
        <ion-item>
          <ion-input v-model="email" label="E-mail" label-placement="stacked" type="email" autocomplete="email" />
        </ion-item>
        <ion-item>
          <ion-input v-model="password" label="Mot de passe" label-placement="stacked" type="password" autocomplete="current-password" />
        </ion-item>
        <ion-text color="danger" v-if="error"><p class="err">{{ error }}</p></ion-text>
        <ion-button expand="block" :disabled="loading" @click="onLogin">
          {{ loading ? 'Connexion...' : 'Se connecter' }}
        </ion-button>
        <ion-button expand="block" fill="clear" router-link="/register">Créer un compte</ion-button>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { IonPage, IonContent, IonItem, IonInput, IonButton, IonText } from '@ionic/vue';
import { useAuth } from '@/composables/useAuth';

const router = useRouter();
const { login, mapError } = useAuth();
const email = ref('');
const password = ref('');
const error = ref('');
const loading = ref(false);

const onLogin = async () => {
  error.value = '';
  if (!email.value || !password.value) { error.value = 'Tous les champs sont obligatoires.'; return; }
  loading.value = true;
  try {
    await login(email.value.trim(), password.value);
    router.replace('/tabs/dashboard');
  } catch (e) {
    error.value = mapError(e);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.auth-wrap { max-width: 420px; margin: 12vh auto 0; }
.brand-logo { width: 72px; height: 72px; display: block; margin: 0 auto 12px; border-radius: 18px; }
h1 { color: var(--ion-color-primary); font-weight: 700; margin-bottom: 0; text-align: center; }
.err { margin: 8px 0; font-size: 0.9rem; }
ion-button { margin-top: 16px; }
</style>
