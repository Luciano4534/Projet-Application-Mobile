"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.dailyReminder = exports.onExpenseCreated = void 0;
const app_1 = require("firebase-admin/app");
const firestore_1 = require("firebase-admin/firestore");
const messaging_1 = require("firebase-admin/messaging");
const firestore_2 = require("firebase-functions/v2/firestore");
const scheduler_1 = require("firebase-functions/v2/scheduler");
const firebase_functions_1 = require("firebase-functions");
(0, app_1.initializeApp)();
const db = (0, firestore_1.getFirestore)();
async function sendToUser(userId, title, body) {
    const tokensSnap = await db.collection('deviceTokens').where('userId', '==', userId).get();
    const tokens = tokensSnap.docs.map((d) => d.data().token).filter(Boolean);
    if (!tokens.length)
        return;
    await (0, messaging_1.getMessaging)().sendEachForMulticast({ tokens, notification: { title, body } });
}
exports.onExpenseCreated = (0, firestore_2.onDocumentCreated)('expenses/{expenseId}', async (event) => {
    const data = event.data?.data();
    if (!data)
        return;
    const userId = data.userId;
    const montant = Number(data.montant || 0);
    await sendToUser(userId, 'Dépense enregistrée', `Une dépense de ${montant} Ar a été ajoutée.`);
    const userSnap = await db.doc(`users/${userId}`).get();
    const budget = Number(userSnap.data()?.budgetMensuel || 0);
    if (budget <= 0)
        return;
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
exports.dailyReminder = (0, scheduler_1.onSchedule)('every day 20:00', async () => {
    const usersSnap = await db.collection('users').get();
    for (const u of usersSnap.docs) {
        try {
            await sendToUser(u.id, 'Rappel KAJIO', "N'oubliez pas d'enregistrer vos dépenses du jour.");
        }
        catch (e) {
            firebase_functions_1.logger.error('Reminder failed', u.id, e);
        }
    }
});
