<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start"><ion-back-button default-href="/tabs/history" /></ion-buttons>
        <ion-title>Reçu</ion-title>
      </ion-toolbar>
    </ion-header>
    <ion-content class="ion-padding">
      <div v-if="loading" class="center"><ion-spinner /></div>
      <ion-card v-else-if="expense" class="receipt-card">
        <ion-card-header>
          <ion-card-subtitle>KAJIO — Reçu de dépense</ion-card-subtitle>
          <ion-card-title>{{ fmt(expense.montant) }} Ar</ion-card-title>
        </ion-card-header>
        <ion-card-content>
          <div class="row"><span class="label">Référence</span><span>{{ expense.id }}</span></div>
          <div class="row"><span class="label">Catégorie</span><span>{{ expense.categorie }}</span></div>
          <div class="row"><span class="label">Date</span><span>{{ expense.date }}</span></div>
          <div class="row"><span class="label">Description</span><span>{{ expense.description || 'Sans description' }}</span></div>
          <div class="row" v-if="expense.createdAt"><span class="label">Enregistrée le</span><span>{{ fmtDate(expense.createdAt) }}</span></div>
        </ion-card-content>
      </ion-card>
      <p v-else class="muted">Dépense introuvable.</p>

      <ion-button expand="block" router-link="/tabs/history">Retour à l'historique</ion-button>
      <ion-button v-if="expense" expand="block" fill="outline" @click="$router.push(`/tabs/expense/${expense.id}`)">Voir le détail</ion-button>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton, IonContent, IonCard, IonCardHeader, IonCardSubtitle, IonCardTitle, IonCardContent, IonButton, IonSpinner } from '@ionic/vue';
import { expenseService } from '@/services/expenseService';
import type { Expense } from '@/models/Expense';

const route = useRoute();
const expense = ref<Expense | null>(null);
const loading = ref(true);
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);
const fmtDate = (iso: string) => {
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? iso : d.toLocaleString('fr-FR');
};

onMounted(async () => {
  expense.value = await expenseService.get(route.params.id as string);
  loading.value = false;
});
</script>

<style scoped>
.center { display:flex; justify-content:center; padding:2rem; }
.receipt-card { max-width: 560px; margin: 0 auto 16px; }
.row { display:flex; justify-content:space-between; gap:12px; padding:10px 0; border-bottom:1px solid var(--ion-color-light-shade, #ddd); }
.row:last-child { border-bottom:none; }
.label { color: var(--ion-color-medium); font-weight: 500; }
.muted { color:#666; text-align:center; }
</style>
