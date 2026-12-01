package com.kajio.moneytrack.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.base.BaseNavActivity;
import com.kajio.moneytrack.models.Expense;
import com.kajio.moneytrack.services.ExpenseService;
import com.kajio.moneytrack.utils.Constants;
import com.kajio.moneytrack.utils.CurrencyUtils;
import com.kajio.moneytrack.utils.DateUtils;

public class ExpenseDetailActivity extends BaseNavActivity {
    private final ExpenseService expenseService = new ExpenseService();
    private TextView textAmount;
    private TextView textCategory;
    private TextView textDate;
    private TextView textDescription;
    private TextView textError;
    private ImageView imageReceipt;
    private String expenseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        textAmount = findViewById(R.id.textDetailAmount);
        textCategory = findViewById(R.id.textDetailCategory);
        textDate = findViewById(R.id.textDetailDate);
        textDescription = findViewById(R.id.textDetailDescription);
        textError = findViewById(R.id.textDetailError);
        imageReceipt = findViewById(R.id.imageDetailReceipt);

        expenseId = getIntent().getStringExtra(Constants.EXTRA_EXPENSE_ID);
        if (expenseId == null) {
            showError(getString(R.string.error_load));
            return;
        }

        MaterialButton edit = findViewById(R.id.buttonEditExpense);
        edit.setOnClickListener(view -> {
            Intent intent = new Intent(this, AddExpenseActivity.class);
            intent.putExtra(Constants.EXTRA_EXPENSE_ID, expenseId);
            startActivity(intent);
        });

        MaterialButton delete = findViewById(R.id.buttonDeleteExpense);
        delete.setOnClickListener(view -> confirmDelete());

        loadExpense();
    }

    @Override
    protected int getSelectedNavItem() {
        return R.id.nav_history;
    }

    private void loadExpense() {
        expenseService.getById(expenseId, new ExpenseService.Callback<Expense>() {
            @Override
            public void onSuccess(Expense expense) {
                textError.setVisibility(View.GONE);
                textAmount.setText(CurrencyUtils.format(expense.getMontant()));
                textCategory.setText(expense.getCategorie());
                textDate.setText(DateUtils.formatDateTime(expense.getDate()));
                textDescription.setText(expense.getDescription());

                String imageUrl = expense.getImageUrl();
                if (imageUrl == null || imageUrl.isEmpty()) {
                    imageReceipt.setVisibility(View.GONE);
                } else {
                    imageReceipt.setVisibility(View.VISIBLE);
                    Glide.with(imageReceipt).load(imageUrl).into(imageReceipt);
                }
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setPositiveButton(R.string.delete_confirm_yes, (dialog, which) -> deleteExpense())
                .setNegativeButton(R.string.delete_confirm_no, null)
                .show();
    }

    private void deleteExpense() {
        expenseService.delete(expenseId, new ExpenseService.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(ExpenseDetailActivity.this,
                        R.string.expense_deleted, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                showError(message);
            }
        });
    }

    private void showError(String message) {
        textError.setText(message);
        textError.setVisibility(View.VISIBLE);
    }
}
