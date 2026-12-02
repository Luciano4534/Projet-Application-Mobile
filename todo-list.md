# KAJIO — Todo-list (Vue 3 + Ionic + Capacitor + Firebase)

## Partie Luciano 

- [x] Migration architecture: ancien projet Android natif supprimé/remplacé par le nouveau socle.
- [x] Nouveau socle Vue 3 + TypeScript + Vite + Ionic Vue + Capacitor créé.
- [x] Firebase config via `.env` / `.env.example` (pas de secrets hardcodés dans le code).
- [x] Modèles TS: `User`, `Expense`, `Budget`.
- [x] Services Firebase: `authService`, `expenseService`, `storageService`, `notificationService`.
- [x] Vues: Login, Register, Dashboard, Historique, Ajout/Modif, Détail, Budget, Profil, Tabs.
- [x] Route guard auth + redirections.
- [x] Firestore/Storage rules mises à jour (expenses top-level, owner check, deviceTokens).
- [x] Cloud Functions: alerte dépassement budget à la création de dépense + rappel quotidien (20:00).
- [x] Structure Android/Capacitor présente (`android/`, `capacitor.config.ts`).
- [x] `google-services.json` présent dans `android/app/`.

## Partie Ismael 

- [X] Vérifier installation/build functions (`cd functions && npm install && npm run build`).
- [X] Vérifier build frontend sans erreur (`npm run lint && npm run build`).
- [X] Vérifier config Firebase console: Auth Email/Password, Firestore, Storage, FCM, plan Blaze pour Functions.
- [X] Vérifier sync/build Android: `npm run android:build && npx cap open android`.
- [ ] Tester auth réel (inscription, login, session, logout).
- [] Tester CRUD dépenses sur téléphone.
- [ ] Câbler `notificationService.init()` au flux auth/app (actuellement non appelé) puis tester enregistrement token FCM.
- [ ] Déployer règles/functions: `firebase deploy --only firestore:rules,storage,functions`.
- [ ] Vérifier notifications push réelles FCM sur Android (alerte budget, rappel quotidien).
- [ ] Générer APK debug/release signé.

## Commandes utiles
```bash
npm install
cp .env.example .env   # remplir les valeurs Firebase
npm run dev
npm run build
npx cap add android
npm run android:build
npx cap open android
cd functions && npm install && npm run build
firebase deploy --only firestore:rules,storage,functions
```
