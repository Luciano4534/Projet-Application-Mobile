import { initializeApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getMessaging } from 'firebase-admin/messaging';
import { onDocumentCreated } from 'firebase-functions/v2/firestore';
import { onSchedule } from 'firebase-functions/v2/scheduler';
import { logger } from 'firebase-functions';

initializeApp();
const db = getFirestore();

async function sendToUser(userId: string, title: string, body: string) {
  const tokensSnap = await db.collection('deviceTokens').where('userId', '==', userId).get();
  const tokens = tokensSnap.docs.map((d) => d.data().token).filter(Boolean);
  if (!tokens.length) return;
  await getMessaging().sendEachForMulticast({ tokens, notification: { title, body } });
}

export const onExpenseCreated = onDocumentCreated('expenses/{expenseId}', async (event) => {
  const data = event.data?.data();
  if (!data) return;
  const userId = data.userId as string;
  const montant = Number(data.montant || 0);

  await sendToUser(userId, 'Dépense enregistrée', `Une dépense de ${montant} Ar a été ajoutée.`);

  const userSnap = await db.doc(`users/${userId}`).get();
  const budget = Number(userSnap.data()?.budgetMensuel || 0);
  if (budget <= 0) return;

  const now = new Date();
  const prefix = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  const expensesSnap = await db.collection('expenses').where('userId', '==', userId).get();
  const total = expensesSnap.docs
    .map((d) => d.data())
    .filter((e) => String(e.date || '').startsWith(prefix))
    .reduce((s, e) => s + Number(e.montant || 0), 0);

  if (total > budget) {
    await sendToUser(userId, 'Budget dépassé', `Votre budget mensuel (${budget} Ar) est dépassé. Total: ${total} Ar.`);
  }
});

export const dailyReminder = onSchedule('every day 20:00', async () => {
  const usersSnap = await db.collection('users').get();
  for (const u of usersSnap.docs) {
    try {
      await sendToUser(u.id, 'Rappel KAJIO', "N'oubliez pas d'enregistrer vos dépenses du jour.");
    } catch (e) {
      logger.error('Reminder failed', u.id, e);
    }
  }
});
