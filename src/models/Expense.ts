export const EXPENSE_CATEGORIES = [
  'Alimentation',
  'Transport',
  'Logement',
  'Études',
  'Santé',
  'Loisirs',
  'Autres'
] as const;

export type ExpenseCategory = (typeof EXPENSE_CATEGORIES)[number];

export interface Expense {
  id: string;
  userId: string;
  montant: number;
  categorie: ExpenseCategory;
  description: string;
  date: string;
  imageUrl?: string;
  createdAt: string;
}

export interface ExpenseInput {
  montant: number;
  categorie: ExpenseCategory;
  description: string;
  date: string;
  imageFile?: File | Blob | null;
  imageUrl?: string;
}
