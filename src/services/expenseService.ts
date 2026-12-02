import {
  collection, doc, addDoc, updateDoc, deleteDoc, getDoc, getDocs,
  query, where, serverTimestamp, Timestamp
} from 'firebase/firestore';
import { db } from './firebase';
import type { Expense, ExpenseInput, ExpenseCategory } from '@/models/Expense';

const col = 'expenses';

const toExpense = (id: string, d: Record<string, any>): Expense => ({
  id,
  userId: d.userId,
  montant: Number(d.montant ?? 0),
  categorie: d.categorie,
  description: d.description ?? '',
  date: d.date instanceof Timestamp ? d.date.toDate().toISOString().slice(0, 10) : (d.date ?? ''),
  imageUrl: d.imageUrl ?? '',
  createdAt: d.createdAt?.toDate?.()?.toISOString?.() ?? ''
});

export const expenseService = {
  async listByUser(userId: string): Promise<Expense[]> {
    const q = query(collection(db, col), where('userId', '==', userId));
    const snap = await getDocs(q);
    return snap.docs
      .map((d) => toExpense(d.id, d.data()))
      .sort((a, b) => b.date.localeCompare(a.date) || b.createdAt.localeCompare(a.createdAt));
  },

  async get(id: string): Promise<Expense | null> {
    const snap = await getDoc(doc(db, col, id));
    return snap.exists() ? toExpense(snap.id, snap.data()) : null;
  },

  async add(userId: string, input: ExpenseInput): Promise<string> {
    const ref = await addDoc(collection(db, col), {
      userId,
      montant: Number(input.montant),
      categorie: input.categorie,
      description: input.description,
      date: input.date,
      imageUrl: input.imageUrl ?? '',
      createdAt: serverTimestamp()
    });
    return ref.id;
  },

  async update(id: string, input: Partial<ExpenseInput>): Promise<void> {
    const payload: Record<string, any> = {};
    if (input.montant !== undefined) payload.montant = Number(input.montant);
    if (input.categorie !== undefined) payload.categorie = input.categorie;
    if (input.description !== undefined) payload.description = input.description;
    if (input.date !== undefined) payload.date = input.date;
    if (input.imageUrl !== undefined) payload.imageUrl = input.imageUrl;
    await updateDoc(doc(db, col, id), payload);
  },

  async remove(id: string): Promise<void> {
    await deleteDoc(doc(db, col, id));
  },

  filterByCategory(expenses: Expense[], category: ExpenseCategory | 'Toutes'): Expense[] {
    if (category === 'Toutes') return expenses;
    return expenses.filter((e) => e.categorie === category);
  },

  search(expenses: Expense[], term: string): Expense[] {
    const t = term.trim().toLowerCase();
    if (!t) return expenses;
    return expenses.filter((e) =>
      e.description.toLowerCase().includes(t) || e.categorie.toLowerCase().includes(t)
    );
  },

  total(expenses: Expense[]): number {
    return expenses.reduce((s, e) => s + Number(e.montant || 0), 0);
  }
};
