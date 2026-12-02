import { Capacitor } from '@capacitor/core';
import { PushNotifications } from '@capacitor/push-notifications';
import { doc, setDoc, serverTimestamp } from 'firebase/firestore';
import { db } from './firebase';

export const notificationService = {
  async init(userId: string): Promise<void> {
    if (!Capacitor.isNativePlatform()) return;

    let perm = await PushNotifications.checkPermissions();
    if (perm.receive === 'prompt') {
      perm = await PushNotifications.requestPermissions();
    }
    if (perm.receive !== 'granted') return;

    await PushNotifications.register();

    PushNotifications.addListener('registration', async (token) => {
      await setDoc(doc(db, 'deviceTokens', token.value), {
        userId,
        token: token.value,
        platform: Capacitor.getPlatform(),
        updatedAt: serverTimestamp()
      }, { merge: true });
      await setDoc(doc(db, 'users', userId), { fcmToken: token.value }, { merge: true });
    });

    PushNotifications.addListener('registrationError', (err) => {
      console.error('Push registration error', err);
    });
  }
};
