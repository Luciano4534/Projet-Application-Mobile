import { ref } from 'vue';
import type { Expense, ExpenseInput } from '@/models/Expense';
import { expenseService } from '@/services/expenseService';

const expenses = ref<Expense[]>([]);
const loading = ref(false);

export function useExpenses() {
  const fetchForUser = async (userId: string) => {
    loading.value = true;
    try {
      expenses.value = await expenseService.listByUser(userId);
    } finally {
      loading.value = false;
    }
  };

  const add = async (userId: string, input: ExpenseInput) => {
    const id = await expenseService.add(userId, input);
    await fetchForUser(userId);
    return id;
  };

  const update = async (id: string, input: Partial<ExpenseInput>, userId: string) => {
    await expenseService.update(id, input);
    await fetchForUser(userId);
  };

  const remove = async (id: string, userId: string) => {
    await expenseService.remove(id);
    await fetchForUser(userId);
  };

  return { expenses, loading, fetchForUser, add, update, remove };
}
