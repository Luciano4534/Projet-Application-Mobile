<template>
  <ion-page>
    <ion-content class="ion-padding">
      <div class="auth-wrap">
        <img src="/logo.svg" class="brand-logo" alt="KAJIO" />
        <h1>Créer un compte</h1>
        <ion-item><ion-input v-model="nom" label="Nom" label-placement="stacked" /></ion-item>
        <ion-item><ion-input v-model="email" label="E-mail" label-placement="stacked" type="email" /></ion-item>
        <ion-item><ion-input v-model="password" label="Mot de passe" label-placement="stacked" type="password" /></ion-item>
        <ion-text color="danger" v-if="error"><p class="err">{{ error }}</p></ion-text>
        <ion-button expand="block" :disabled="loading" @click="onRegister">
          {{ loading ? 'Création...' : 'S\'inscrire' }}
        </ion-button>
        <ion-button expand="block" fill="clear" router-link="/login">Déjà un compte ? Se connecter</ion-button>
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
const { register, mapError } = useAuth();
const nom = ref(''); const email = ref(''); const password = ref('');
const error = ref(''); const loading = ref(false);

const onRegister = async () => {
  error.value = '';
  if (!nom.value || !email.value || !password.value) { error.value = 'Tous les champs sont obligatoires.'; return; }
  if (password.value.length < 6) { error.value = 'Mot de passe: 6 caractères minimum.'; return; }
  loading.value = true;
  try {
    await register(nom.value.trim(), email.value.trim(), password.value);
    router.replace('/tabs/dashboard');
  } catch (e) {
    error.value = mapError(e);
  } finally { loading.value = false; }
};
</script>

<style scoped>
.auth-wrap { max-width: 420px; margin: 8vh auto 0; }
.brand-logo { width: 72px; height: 72px; display: block; margin: 0 auto 12px; border-radius: 18px; }
h1 { color: var(--ion-color-primary); font-weight: 700; text-align: center; }
.err { margin: 8px 0; font-size: 0.9rem; }
ion-button { margin-top: 16px; }
</style>
