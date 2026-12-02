import {
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
  signOut,
  onAuthStateChanged,
  updateProfile,
  type User
} from 'firebase/auth';
import { doc, getDoc, setDoc, serverTimestamp } from 'firebase/firestore';
import { auth, db } from './firebase';
import type { UserProfile } from '@/models/User';

const usersCol = 'users';

export const authService = {
  onAuthStateChanged(callback: (user: User | null) => void) {
    return onAuthStateChanged(auth, callback);
  },

  async register(nom: string, email: string, password: string): Promise<User> {
    const cred = await createUserWithEmailAndPassword(auth, email, password);
    await updateProfile(cred.user, { displayName: nom });
    await setDoc(doc(db, usersCol, cred.user.uid), {
      nom,
      email,
      dateCreation: serverTimestamp(),
      budgetMensuel: 0
    });
    return cred.user;
  },

  async login(email: string, password: string): Promise<User> {
    const cred = await signInWithEmailAndPassword(auth, email, password);
    return cred.user;
  },

  async logout(): Promise<void> {
    await signOut(auth);
  },

  currentUser(): User | null {
    return auth.currentUser;
  },

  async getProfile(uid: string): Promise<UserProfile | null> {
    const snap = await getDoc(doc(db, usersCol, uid));
    if (!snap.exists()) return null;
    const d = snap.data();
    return {
      uid,
      nom: d.nom ?? '',
      email: d.email ?? '',
      dateCreation: d.dateCreation?.toDate?.()?.toISOString?.() ?? '',
      budgetMensuel: Number(d.budgetMensuel ?? 0),
      fcmToken: d.fcmToken
    };
  },

  async updateBudget(uid: string, budgetMensuel: number): Promise<void> {
    await setDoc(doc(db, usersCol, uid), { budgetMensuel }, { merge: true });
  },

  mapError(err: unknown): string {
    const code = (err as { code?: string })?.code ?? '';
    const map: Record<string, string> = {
      'auth/email-already-in-use': 'Cet e-mail est déjà utilisé.',
      'auth/invalid-email': 'E-mail invalide.',
      'auth/weak-password': 'Mot de passe trop faible (6 caractères min.).',
      'auth/user-not-found': 'Utilisateur introuvable.',
      'auth/wrong-password': 'Mot de passe incorrect.',
      'auth/invalid-credential': 'Identifiants invalides.',
      'auth/network-request-failed': 'Erreur réseau. Vérifiez votre connexion.',
      'auth/too-many-requests': 'Trop de tentatives. Réessayez plus tard.'
    };
    return map[code] ?? 'Une erreur est survenue. Veuillez réessayer.';
  }
};
