<template>
  <ion-page>
    <ion-header><ion-toolbar><ion-title>Budget</ion-title></ion-toolbar></ion-header>
    <ion-content class="ion-padding">
      <ion-card>
        <ion-card-header><ion-card-title>Budget mensuel</ion-card-title></ion-card-header>
        <ion-card-content>
          <ion-item>
            <ion-input v-model.number="budget" type="number" label="Montant (Ar)" label-placement="stacked" />
          </ion-item>
          <ion-button expand="block" :disabled="saving" @click="saveBudget">
            {{ saving ? 'Enregistrement...' : 'Enregistrer le budget' }}
          </ion-button>
          <ion-text color="success" v-if="msg"><p>{{ msg }}</p></ion-text>
        </ion-card-content>
      </ion-card>
      <ion-card>
        <ion-card-header><ion-card-title>Résumé du mois</ion-card-title></ion-card-header>
        <ion-card-content>
          <p>Dépenses: <strong>{{ fmt(monthTotal) }} Ar</strong></p>
          <p>Budget: <strong>{{ fmt(profile?.budgetMensuel ?? 0) }} Ar</strong></p>
          <p>Restant: <strong :style="{ color: restant < 0 ? '#c62828' : '#1b5e20' }">{{ fmt(restant) }} Ar</strong></p>
        </ion-card-content>
      </ion-card>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonContent, IonCard, IonCardHeader, IonCardTitle, IonCardContent, IonItem, IonInput, IonButton, IonText } from '@ionic/vue';
import { useAuth } from '@/composables/useAuth';
import { useExpenses } from '@/composables/useExpenses';

const { currentUser, profile, updateBudget, refreshProfile } = useAuth();
const { expenses, fetchForUser } = useExpenses();
const budget = ref(0); const saving = ref(false); const msg = ref('');
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);
const monthPrefix = `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}`;
const monthTotal = computed(() => expenses.value.filter(e => e.date?.startsWith(monthPrefix)).reduce((s, e) => s + e.montant, 0));
const restant = computed(() => (profile.value?.budgetMensuel ?? 0) - monthTotal.value);

const sync = () => { budget.value = profile.value?.budgetMensuel ?? 0; };
onMounted(async () => { if (currentUser.value) await fetchForUser(currentUser.value.uid); sync(); });
watch(profile, sync);

const saveBudget = async () => {
  if (!currentUser.value) return;
  saving.value = true; msg.value = '';
  try {
    await updateBudget(currentUser.value.uid, Number(budget.value || 0));
    await refreshProfile();
    msg.value = 'Budget enregistré.';
  } finally { saving.value = false; }
};
</script>
