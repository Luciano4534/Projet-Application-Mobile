<template>
  <ion-page>
    <ion-header><ion-toolbar><ion-title>Tableau de bord</ion-title></ion-toolbar></ion-header>
    <ion-content class="ion-padding">
      <ion-refresher slot="fixed" @ionRefresh="refresh($event)"><ion-refresher-content /></ion-refresher>
      <div v-if="loading" class="center"><ion-spinner /></div>
      <template v-else>
        <ion-card color="primary">
          <ion-card-header>
            <ion-card-subtitle>Total du mois</ion-card-subtitle>
            <ion-card-title>{{ fmt(monthTotal) }} Ar</ion-card-title>
          </ion-card-header>
          <ion-card-content>
            {{ monthCount }} dépense(s) · Budget: {{ fmt(profile?.budgetMensuel ?? 0) }} Ar · Restant: {{ fmt(restant) }} Ar
          </ion-card-content>
        </ion-card>

        <ion-card>
          <ion-card-header><ion-card-title>Répartition par catégorie</ion-card-title></ion-card-header>
          <ion-card-content>
            <div v-for="c in byCategory" :key="c.name" class="cat-row">
              <span>{{ c.name }}</span><span>{{ fmt(c.total) }} Ar</span>
            </div>
            <p v-if="!byCategory.length" class="muted">Aucune dépense ce mois.</p>
          </ion-card-content>
        </ion-card>

        <ion-card>
          <ion-card-header><ion-card-title>Dernières dépenses</ion-card-title></ion-card-header>
          <ion-list v-if="recent.length">
            <ion-item v-for="e in recent" :key="e.id" button @click="$router.push(`/tabs/expense/${e.id}`)">
              <ion-label>
                <h2>{{ e.categorie }} — {{ fmt(e.montant) }} Ar</h2>
                <p>{{ e.description || 'Sans description' }} · {{ e.date }}</p>
              </ion-label>
            </ion-item>
          </ion-list>
          <ion-card-content v-else class="muted">Aucune dépense enregistrée.</ion-card-content>
        </ion-card>

        <ion-fab vertical="bottom" horizontal="end" slot="fixed">
          <ion-fab-button router-link="/tabs/add"><ion-icon :icon="addOutline" /></ion-fab-button>
        </ion-fab>
      </template>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonContent, IonCard, IonCardHeader, IonCardSubtitle, IonCardTitle, IonCardContent, IonList, IonItem, IonLabel, IonFab, IonFabButton, IonIcon, IonSpinner, IonRefresher, IonRefresherContent } from '@ionic/vue';
import { addOutline } from 'ionicons/icons';
import { useAuth } from '@/composables/useAuth';
import { useExpenses } from '@/composables/useExpenses';
import { EXPENSE_CATEGORIES } from '@/models/Expense';

const { currentUser, profile, refreshProfile } = useAuth();
const { expenses, loading, fetchForUser } = useExpenses();
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);
const now = new Date();
const monthPrefix = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;

const monthExpenses = computed(() => expenses.value.filter((e) => e.date?.startsWith(monthPrefix)));
const monthTotal = computed(() => monthExpenses.value.reduce((s, e) => s + e.montant, 0));
const monthCount = computed(() => monthExpenses.value.length);
const restant = computed(() => (profile.value?.budgetMensuel ?? 0) - monthTotal.value);
const recent = computed(() => expenses.value.slice(0, 5));
const byCategory = computed(() =>
  EXPENSE_CATEGORIES.map((name) => ({
    name, total: monthExpenses.value.filter((e) => e.categorie === name).reduce((s, e) => s + e.montant, 0)
  })).filter((c) => c.total > 0)
);

const load = async () => { if (currentUser.value) { await fetchForUser(currentUser.value.uid); await refreshProfile(); } };
const refresh = async (ev: CustomEvent) => { await load(); (ev.target as HTMLIonRefresherElement).complete(); };
onMounted(load);
</script>

<style scoped>
.center { display:flex; justify-content:center; padding:2rem; }
.cat-row { display:flex; justify-content:space-between; padding:4px 0; border-bottom:1px solid #eee; }
.muted { color: #666; }
</style>
