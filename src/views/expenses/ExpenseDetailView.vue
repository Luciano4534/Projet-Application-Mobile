<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start"><ion-back-button default-href="/tabs/history" /></ion-buttons>
        <ion-title>Détail dépense</ion-title>
      </ion-toolbar>
    </ion-header>
    <ion-content class="ion-padding">
      <div v-if="loading" class="center"><ion-spinner /></div>
      <template v-else-if="expense">
        <ion-card>
          <img v-if="expense.imageUrl" :src="expense.imageUrl" class="receipt" />
          <ion-card-header>
            <ion-card-subtitle>{{ expense.categorie }} · {{ expense.date }}</ion-card-subtitle>
            <ion-card-title>{{ fmt(expense.montant) }} Ar</ion-card-title>
          </ion-card-header>
          <ion-card-content>{{ expense.description || 'Sans description' }}</ion-card-content>
        </ion-card>
        <ion-button expand="block" @click="$router.push({ path: '/tabs/add', query: { edit: expense.id } })">Modifier</ion-button>
        <ion-button expand="block" color="danger" fill="outline" @click="confirmDelete">Supprimer</ion-button>
      </template>
      <p v-else class="muted">Dépense introuvable.</p>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton, IonContent, IonCard, IonCardHeader, IonCardSubtitle, IonCardTitle, IonCardContent, IonButton, IonSpinner, alertController } from '@ionic/vue';
import { expenseService } from '@/services/expenseService';
import { useAuth } from '@/composables/useAuth';
import { useExpenses } from '@/composables/useExpenses';
import type { Expense } from '@/models/Expense';

const route = useRoute(); const router = useRouter();
const { currentUser } = useAuth();
const { remove } = useExpenses();
const expense = ref<Expense | null>(null);
const loading = ref(true);
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);

onMounted(async () => {
  expense.value = await expenseService.get(route.params.id as string);
  loading.value = false;
});

const confirmDelete = async () => {
  const alert = await alertController.create({
    header: 'Supprimer',
    message: 'Supprimer cette dépense ?',
    buttons: [
      { text: 'Annuler', role: 'cancel' },
      { text: 'Supprimer', role: 'destructive', handler: async () => {
        if (expense.value && currentUser.value) {
          await remove(expense.value.id, currentUser.value.uid);
          router.replace('/tabs/history');
        }
      }}
    ]
  });
  await alert.present();
};
</script>

<style scoped>
.center { display:flex; justify-content:center; padding:2rem; }
.receipt { width:100%; max-height:260px; object-fit:cover; }
.muted { color:#666; }
</style>
