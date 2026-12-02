<template>
  <ion-page>
    <ion-header><ion-toolbar><ion-title>Historique</ion-title></ion-toolbar></ion-header>
    <ion-content class="ion-padding">
      <ion-searchbar v-model="searchTerm" placeholder="Rechercher..." />
      <ion-item>
        <ion-select v-model="category" label="Catégorie" interface="popover">
          <ion-select-option value="Toutes">Toutes</ion-select-option>
          <ion-select-option v-for="c in EXPENSE_CATEGORIES" :key="c" :value="c">{{ c }}</ion-select-option>
        </ion-select>
      </ion-item>
      <div v-if="loading" class="center"><ion-spinner /></div>
      <ion-list v-else-if="filtered.length">
        <ion-item v-for="e in filtered" :key="e.id" button @click="$router.push(`/tabs/expense/${e.id}`)">
          <ion-label>
            <h2>{{ e.categorie }} — {{ fmt(e.montant) }} Ar</h2>
            <p>{{ e.description || 'Sans description' }}</p>
            <p>{{ e.date }}</p>
          </ion-label>
        </ion-item>
      </ion-list>
      <div v-else class="center muted">Aucune dépense trouvée.</div>
      <ion-item lines="none"><ion-label><strong>Total: {{ fmt(total) }} Ar</strong></ion-label></ion-item>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonContent, IonList, IonItem, IonLabel, IonSearchbar, IonSelect, IonSelectOption, IonSpinner } from '@ionic/vue';
import { useAuth } from '@/composables/useAuth';
import { useExpenses } from '@/composables/useExpenses';
import { EXPENSE_CATEGORIES, type ExpenseCategory } from '@/models/Expense';
import { expenseService } from '@/services/expenseService';

const { currentUser } = useAuth();
const { expenses, loading, fetchForUser } = useExpenses();
const searchTerm = ref('');
const category = ref<ExpenseCategory | 'Toutes'>('Toutes');
const fmt = (n: number) => new Intl.NumberFormat('fr-MG').format(n || 0);

const filtered = computed(() => {
  let list = expenseService.filterByCategory(expenses.value, category.value);
  list = expenseService.search(list, searchTerm.value);
  return list;
});
const total = computed(() => expenseService.total(filtered.value));

const load = async () => { if (currentUser.value) await fetchForUser(currentUser.value.uid); };
onMounted(load);
watch(currentUser, load);
</script>

<style scoped>
.center { display:flex; justify-content:center; padding:2rem; }
.muted { color:#666; }
</style>
