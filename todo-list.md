# KAJIO — Todo-list de développement

## État actuel

- [x] Structure générale créée : Gradle, manifeste, 7 activities, base, adapters, models, services, notifications, utils, layouts vides, thème vert, menu de navigation, dossiers de ressources.
- [x] Partie A implémentée : authentification, navigation, modèle/service des dépenses, liste et fiche.
- [ ] Tests sur téléphone et déploiement des règles Firebase en attente.

---

## Partie A — Luciano 

### A1. Fondations, configuration et navigation 

- [x] Créer le projet Firebase dans la console, activer Authentication (e-mail/mot de passe), Cloud Firestore, Storage et Cloud Messaging.
- [x] Ajouter l'application Android avec le package `com.kajio.moneytrack` et placer `google-services.json` dans `app/`.
- [x] Sync Gradle et wrapper en place ; `local.properties` à régénérer par Android Studio sur Windows (chemin SDK Linux actuel).
- [x] Générer les icônes de lancement avec Image Asset Studio (remplacer les `.gitkeep` de `mipmap-*`).
- [x] Implémenter `BaseNavActivity` : `BottomNavigationView` avec `menu/bottom_nav.xml` et navigation vers Accueil, Historique, Ajouter, Profil.
- [x] Vérifier : `./gradlew assembleDebug` compile (JDK 17) ; équivalent Windows `.\gradlew assembleDebug`.

### A2. Module 1 — Authentification Firebase

- [x] `AuthService` : inscription (nom + e-mail + mot de passe), connexion, déconnexion, utilisateur courant, traduction des erreurs Firebase.
- [x] Compléter `activity_login.xml` et `activity_register.xml` : champs, boutons, indicateur de chargement, messages d'erreur.
- [x] `LoginActivity` et `RegisterActivity` : validation des champs, gestion des erreurs réseau, maintien de la session.
- [x] Créer le document `users/{uid}` (nom, email, dateCreation, budgetMensuel) après inscription.
- [x] Redirection automatique vers `MainActivity` si l'utilisateur est déjà connecté.
- [ ] Vérifier sur le téléphone : inscription, connexion, déconnexion, session conservée après redémarrage.

### A3. Modèles, services et sécurité Firestore

- [x] Finaliser `Expense`, `Category`, `UserProfile` (getters/setters et correspondance Firestore).
- [x] `ExpenseService` : ajout, modification, suppression, liste triée par date décroissante, filtres catégorie et période (sous-collection `users/{uid}/expenses`).
- [x] Écrire les règles Firestore : `request.auth != null && request.auth.uid == userId` sur `users/{userId}` et `users/{userId}/expenses/{expenseId}`.
- [ ] Créer l'index composite `categorie + date` demandé par Firestore pour les filtres.
- [ ] Publier les règles : `firebase deploy --only firestore:rules,storage`.
- [ ] Vérifier qu'un utilisateur connecté ne peut lire/écrire que ses propres dépenses.

### A4. Module 2 — Liste et fiche des dépenses

- [x] Compléter `item_expense.xml` et transformer `ExpenseAdapter` en `RecyclerView.Adapter` avec `ViewHolder`, `DiffUtil` et clic sur un élément.
- [x] `HistoryActivity` : RecyclerView, état vide, indicateur de chargement, filtres par catégorie et par date.
- [x] `ExpenseDetailActivity` : affichage complet de la dépense, suppression avec confirmation, bouton Modifier qui transmet l'identifiant à `AddExpenseActivity`.
- [ ] Vérifier : liste, fiche, filtres et suppression avec de vraies données Firestore.

---

## Point de passage — validation avant que Ismael commence

- [x] Partie A entièrement compilée : `./gradlew assembleDebug` sans erreur (JDK 17, Linux) ; `./gradlew lintDebug` sans erreur (warnings restants à corriger en B4).
- [ ] Authentification Firebase réellement testée sur le Mi 11.
- [ ] `google-services.json` en place ; règles Firestore/Storage à publier (`firebase deploy`).
- [ ] Liste et fiche fonctionnelles avec des dépenses réelles.
- [ ] Luciano transmet à Ismael : l'état du build (`BUILD SUCCESSFUL`, APK `app/build/outputs/apk/debug/app-debug.apk`), la liste des fichiers modifiés et les points bloquants (index composite, déploiement des règles, tests téléphone).
- [ ] Sur Windows : régénérer `local.properties` via Android Studio (le chemin SDK pointe actuellement vers Linux).

---

## Partie B — Ismael

### B1. Module 3 — Formulaire avec upload d'image

- [ ] Compléter `activity_add_expense.xml` : montant, catégorie (Spinner alimenté par `arrays.xml`), description, date, aperçu du reçu, boutons Enregistrer/Annuler.
- [ ] `ImagePickerHelper` : sélection depuis la galerie, permissions `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE`, aperçu avec Glide.
- [ ] `StorageService` : upload vers `receipts/{uid}/{horodatage}.jpg` et récupération de l'URL de téléchargement.
- [ ] `AddExpenseActivity` : validation, enregistrement dans Firestore, indicateur de chargement, message de confirmation, mode édition via l'identifiant reçu de la fiche.
- [ ] Écrire les règles Storage : accès limité à `receipts/{userId}/...` pour l'utilisateur connecté.
- [ ] Vérifier : ajout avec reçu, ajout sans reçu, modification d'une dépense existante.

### B2. Tableau de bord et budget mensuel

- [ ] `MainActivity` : total des dépenses du mois, nombre de dépenses, dernières dépenses, répartition par catégorie, bouton d'ajout.
- [ ] `BudgetService` : lecture/écriture du budget mensuel dans `users/{uid}`.
- [ ] `ProfileActivity` : informations utilisateur, saisie du budget, déconnexion.
- [ ] Vérifier que les chiffres affichés correspondent aux données Firestore.

### B3. Module 4 — Notifications et backend Firebase

- [ ] `MoneyTrackMessagingService` : réception du token FCM et enregistrement dans `users/{uid}.fcmToken`, affichage des notifications avec canal dédié.
- [ ] Demande de permission `POST_NOTIFICATIONS` sur Android 13+ et vérification sur MIUI (autorisation notifications + démarrage automatique).
- [ ] Activer le plan Blaze, installer Firebase CLI, initialiser Cloud Functions.
- [ ] Cloud Functions : alerte de dépassement du budget mensuel et rappel quotidien via Cloud Scheduler.
- [ ] Déployer : `firebase deploy --only functions,firestore:rules,storage`.
- [ ] Tester réellement les deux notifications sur le Mi 11 ; ne pas cocher cette section si le déploiement n'a pas été fait.

### B4. Finalisation et livraison

- [ ] `.\gradlew lintDebug` puis correction des avertissements.
- [ ] `.\gradlew assembleDebug` et installation : `adb install -r app\build\outputs\apk\debug\app-debug.apk`.
- [ ] Rédiger `README.md` : configuration Firebase, configuration des notifications, compilation, génération de l'APK, installation et test.
- [ ] Générer un APK release signé avec un keystore stocké hors du dépôt.
- [ ] Vérification finale des quatre consignes du TP : login Firebase, liste et fiche, formulaire avec upload d'image, notifications et backend Firebase.

---

## Commandes utiles (Windows PowerShell, depuis la racine du projet)

```powershell
cd "C:\chemin\vers\Projet-Application-Mobile"
.\gradlew assembleDebug
.\gradlew lintDebug
.\gradlew assembleRelease
adb install -r app\build\outputs\apk\debug\app-debug.apk
npm install -g firebase-tools
firebase login
firebase init functions
firebase deploy --only functions,firestore:rules,storage
```
