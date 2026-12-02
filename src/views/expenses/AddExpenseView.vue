<template>
  <ion-page>
    <ion-header><ion-toolbar><ion-title>{{ editId ? 'Modifier' : 'Ajouter' }} une dépense</ion-title></ion-toolbar></ion-header>
    <ion-content class="ion-padding">
      <ion-item><ion-input v-model.number="montant" type="number" label="Montant (Ar)" label-placement="stacked" /></ion-item>
      <ion-item>
        <ion-select v-model="categorie" label="Catégorie" label-placement="stacked">
          <ion-select-option v-for="c in EXPENSE_CATEGORIES" :key="c" :value="c">{{ c }}</ion-select-option>
        </ion-select>
      </ion-item>
      <ion-item><ion-input v-model="description" label="Description" label-placement="stacked" /></ion-item>
      <ion-item><ion-input v-model="date" type="date" label="Date" label-placement="stacked" /></ion-item>

      <div class="img-actions">
        <ion-button size="small" fill="outline" @click="pickImage">Galerie</ion-button>
        <ion-button size="small" fill="outline" @click="takePhoto">Caméra</ion-button>
      </div>
      <img v-if="preview" :src="preview" class="preview" />

      <ion-text color="danger" v-if="error"><p class="err">{{ error }}</p></ion-text>
      <ion-text color="success" v-if="success"><p class="ok">{{ success }}</p></ion-text>
      <ion-button expand="block" :disabled="saving" @click="save">
        {{ saving ? 'Enregistrement...' : 'Enregistrer' }}
      </ion-button>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { IonPage, IonHeader, IonToolbar, IonTitle, IonContent, IonItem, IonInput, IonSelect, IonSelectOption, IonButton, IonText } from '@ionic/vue';
import { Camera, CameraResultType, CameraSource } from '@capacitor/camera';
import { useAuth } from '@/composables/useAuth';
import { useExpenses } from '@/composables/useExpenses';
import { expenseService } from '@/services/expenseService';
import { storageService } from '@/services/storageService';
import { EXPENSE_CATEGORIES, type ExpenseCategory } from '@/models/Expense';

const route = useRoute(); const router = useRouter();
const { currentUser } = useAuth();
const { add, update } = useExpenses();

const editId = ref<string | null>(null);
const montant = ref<number | null>(null);
const categorie = ref<ExpenseCategory>('Alimentation');
const description = ref('');
const date = ref(new Date().toISOString().slice(0, 10));
const imageBlob = ref<Blob | null>(null);
const existingImageUrl = ref('');
const preview = ref('');
const error = ref(''); const success = ref(''); const saving = ref(false);

const loadEdit = async () => {
  const id = route.query.edit as string | undefined;
  if (!id) return;
  editId.value = id;
  const e = await expenseService.get(id);
  if (!e) return;
  montant.value = e.montant; categorie.value = e.categorie; description.value = e.description;
  date.value = e.date; existingImageUrl.value = e.imageUrl || ''; preview.value = e.imageUrl || '';
};

onMounted(loadEdit);

const toBlob = async (webPath: string) => { const r = await fetch(webPath); return r.blob(); };

const pickImage = async () => {
  try {
    const img = await Camera.getPhoto({ resultType: CameraResultType.Uri, source: CameraSource.Photos, quality: 80 });
    if (img.webPath) { preview.value = img.webPath; imageBlob.value = await toBlob(img.webPath); }
  } catch { /* user cancelled */ }
};
const takePhoto = async () => {
  try {
    const img = await Camera.getPhoto({ resultType: CameraResultType.Uri, source: CameraSource.Camera, quality: 80 });
    if (img.webPath) { preview.value = img.webPath; imageBlob.value = await toBlob(img.webPath); }
  } catch { /* user cancelled */ }
};

const save = async () => {
  error.value = ''; success.value = '';
  if (!currentUser.value) { error.value = 'Utilisateur non connecté.'; return; }
  if (!montant.value || montant.value <= 0) { error.value = 'Montant invalide.'; return; }
  if (!categorie.value || !date.value) { error.value = 'Catégorie et date obligatoires.'; return; }
  saving.value = true;
  try {
    let imageUrl = existingImageUrl.value;
    if (imageBlob.value) imageUrl = await storageService.uploadReceipt(currentUser.value.uid, imageBlob.value);
    const payload = { montant: montant.value, categorie: categorie.value, description: description.value, date: date.value, imageUrl };
    let id = editId.value;
    if (id) await update(id, payload, currentUser.value.uid);
    else id = await add(currentUser.value.uid, payload);
    success.value = 'Dépense enregistrée.';
    setTimeout(() => router.replace(`/tabs/receipt/${id}`), 600);
  } catch (e) {
    error.value = (e as Error)?.message ?? 'Erreur lors de l\'enregistrement.';
  } finally { saving.value = false; }
};
</script>

<style scoped>
.img-actions { display:flex; gap:8px; margin:12px 0; }
.preview { width:100%; max-height:220px; object-fit:cover; border-radius:8px; margin-bottom:12px; }
.err { margin:8px 0; } .ok { margin:8px 0; }
</style>
