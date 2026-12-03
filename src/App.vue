<template>
  <ion-app>
    <ion-content v-if="!firebaseConfigured" class="ion-padding">
      <div class="setup-message">
        <h1>Configuration Firebase manquante</h1>
        <p>Copiez <code>.env.example</code> vers <code>.env</code>, puis remplacez les valeurs d’exemple par celles de votre projet Firebase.</p>
        <p>Redémarrez l’application après cette configuration. Pour Android, relancez <code>npm run android:build</code>.</p>
      </div>
    </ion-content>
    <ion-router-outlet v-else />
  </ion-app>
</template>

<script setup lang="ts">
import { IonApp, IonContent, IonRouterOutlet } from '@ionic/vue';
import { onMounted } from 'vue';
import { useAuth } from '@/composables/useAuth';
import { firebaseConfigured } from '@/services/firebase';

const { init } = useAuth();
onMounted(() => {
  if (firebaseConfigured) init();
});
</script>

<style scoped>
.setup-message {
  max-width: 36rem;
  margin: 15vh auto 0;
  line-height: 1.5;
}
</style>
