# KAJIO

Application mobile de gestion des dépenses quotidiennes 

## Stack
- Vue 3 + TypeScript (Composition API) + Vite
- Ionic Vue + Capacitor (Android)
- Firebase: Auth, Cloud Firestore, Storage, Cloud Messaging, Cloud Functions

## Prérequis
- Node.js >= 20 (recommandé 22), npm
- Firebase CLI (`npm i -g firebase-tools`) pour déploiement rules/functions
- Android Studio + SDK Android pour build APK
- Compte Firebase (projet configuré)

## Installation
```bash
npm install
cp .env.example .env
# Renseigner les valeurs Firebase dans .env
```

## Variables d'environnement
Voir `.env.example`. Ne jamais committer `.env` ni de secrets.

## Développement
```bash
npm run dev          # navigateur
npm run build        # typecheck + build production
npm run lint         # typecheck seul
```

## Firebase
- Auth: activer Email/Password.
- Firestore/Storage: publier les règles.
- Functions: plan Blaze requis pour Cloud Scheduler/FCM en production.

```bash
cd functions && npm install && npm run build && cd ..
firebase login
firebase deploy --only firestore:rules,storage,functions
```

## Android / Capacitor
```bash
npx cap add android          # première fois
# Placer google-services.json dans android/app/
npm run android:build        # build web + cap sync android
npx cap open android         # ouvrir Android Studio
```

Générer APK debug depuis Android Studio, ou `./gradlew assembleDebug` dans `android/`.
Tester sur téléphone réel (ex. Xiaomi Mi 11): débogage USB + installer via USB.

## Structure
```
src/          # app Vue/Ionic/TS
functions/    # Firebase Cloud Functions
public/       # assets statiques
android/      # projet Capacitor Android (généré)
```

## Fonctionnalités TP
1. Authentification Firebase (inscription, connexion, session, garde routes).
2. Dépenses: liste, fiche, modification, suppression, filtre/recherche, total.
3. Formulaire + upload image reçu (galerie/caméra) vers Firebase Storage.
4. Notifications/backend: FCM token, alerte budget dépassé, rappel quotidien (Cloud Functions).
