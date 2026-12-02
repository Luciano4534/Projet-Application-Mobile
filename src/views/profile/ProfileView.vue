<template>
  <ion-page>
    <ion-header><ion-toolbar><ion-title>Profil</ion-title></ion-toolbar></ion-header>
    <ion-content class="ion-padding">
      <ion-card v-if="profile">
        <ion-card-header><ion-card-title>{{ profile.nom }}</ion-card-title></ion-card-header>
        <ion-card-content>
          <p><strong>Email:</strong> {{ profile.email }}</p>
          <p><strong>Budget mensuel:</strong> {{ fmt(profile.budgetMensuel) }} Ar</p>
        </ion-card-content>
      </ion-card>
      <ion-button expand="block" color="danger" @click="onLogout">Se déconnecter</ion-button>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonContent, IonCard, IonCardHeader, IonCardTitle, IonCardContent, IonButton } from '@ionic/vue';
import { useAuth } from '@/composables/useAuth';

const router = useRouter();
const { profile, logout } = useAuth();
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);
const onLogout = async () => { await logout(); router.replace('/login'); };
</script>
