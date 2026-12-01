package com.kajio.moneytrack.services;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.kajio.moneytrack.models.Expense;
import com.kajio.moneytrack.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class ExpenseService {
    public interface Callback<T> {
        void onSuccess(T result);

        void onError(String message);
    }

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public void add(Expense expense, Callback<String> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError("Utilisateur non connecté.");
            return;
        }
        DocumentReference reference = expenses(uid).document();
        expense.setId(reference.getId());
        expense.setUserId(uid);
        reference.set(expense)
                .addOnSuccessListener(ignored -> callback.onSuccess(reference.getId()))
                .addOnFailureListener(error -> callback.onError(errorMessage(error)));
    }

    public void update(Expense expense, Callback<Void> callback) {
        String uid = currentUid();
        if (uid == null || expense.getId() == null) {
            callback.onError("Dépense introuvable.");
            return;
        }
        expense.setUserId(uid);
        expenses(uid).document(expense.getId()).set(expense)
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(error -> callback.onError(errorMessage(error)));
    }

    public void delete(String expenseId, Callback<Void> callback) {
        String uid = currentUid();
        if (uid == null || expenseId == null) {
            callback.onError("Dépense introuvable.");
            return;
        }
        expenses(uid).document(expenseId).delete()
                .addOnSuccessListener(ignored -> callback.onSuccess(null))
                .addOnFailureListener(error -> callback.onError(errorMessage(error)));
    }

    public void getById(String expenseId, Callback<Expense> callback) {
        String uid = currentUid();
        if (uid == null || expenseId == null) {
            callback.onError("Dépense introuvable.");
            return;
        }
        expenses(uid).document(expenseId).get()
                .addOnSuccessListener(snapshot -> {
                    Expense expense = toExpense(snapshot);
                    if (expense == null) {
                        callback.onError("Dépense introuvable.");
                    } else {
                        callback.onSuccess(expense);
                    }
                })
                .addOnFailureListener(error -> callback.onError(errorMessage(error)));
    }

    public void load(String category, long from, long to, Callback<List<Expense>> callback) {
        String uid = currentUid();
        if (uid == null) {
            callback.onError("Utilisateur non connecté.");
            return;
        }
        Query query = expenses(uid);
        if (category != null && !category.isEmpty()) {
            query = query.whereEqualTo("categorie", category);
        }
        if (from > 0) {
            query = query.whereGreaterThanOrEqualTo("date", from);
        }
        if (to > 0) {
            query = query.whereLessThanOrEqualTo("date", to);
        }
        query = query.orderBy("date", Query.Direction.DESCENDING);
        query.get()
                .addOnSuccessListener(snapshots -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (DocumentSnapshot snapshot : snapshots) {
                        Expense expense = toExpense(snapshot);
                        if (expense != null) {
                            expenses.add(expense);
                        }
                    }
                    callback.onSuccess(expenses);
                })
                .addOnFailureListener(error -> callback.onError(errorMessage(error)));
    }

    private CollectionReference expenses(String uid) {
        return firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .collection(Constants.COLLECTION_EXPENSES);
    }

    private String currentUid() {
        return auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
    }

    private Expense toExpense(DocumentSnapshot snapshot) {
        Expense expense = snapshot.toObject(Expense.class);
        if (expense != null) {
            expense.setId(snapshot.getId());
        }
        return expense;
    }

    private String errorMessage(Exception error) {
        String message = error.getMessage();
        return message == null || message.isEmpty() ? "Erreur Firestore. Réessayez." : message;
    }
}
