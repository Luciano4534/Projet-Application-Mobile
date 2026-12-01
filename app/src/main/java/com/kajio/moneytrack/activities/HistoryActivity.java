package com.kajio.moneytrack.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.adapters.ExpenseAdapter;
import com.kajio.moneytrack.base.BaseNavActivity;
import com.kajio.moneytrack.models.Expense;
import com.kajio.moneytrack.services.ExpenseService;
import com.kajio.moneytrack.utils.Constants;
import com.kajio.moneytrack.utils.DateUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class HistoryActivity extends BaseNavActivity {
    private final ExpenseService expenseService = new ExpenseService();
    private ExpenseAdapter adapter;
    private Spinner spinnerCategory;
    private MaterialButton buttonFrom;
    private MaterialButton buttonTo;
    private TextView textEmpty;
    private TextView textError;
    private ProgressBar progress;
    private long from;
    private long to;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        spinnerCategory = findViewById(R.id.spinnerCategoryFilter);
        buttonFrom = findViewById(R.id.buttonFromDate);
        buttonTo = findViewById(R.id.buttonToDate);
        textEmpty = findViewById(R.id.textEmptyHistory);
        textError = findViewById(R.id.textHistoryError);
        progress = findViewById(R.id.progressHistory);

        RecyclerView recycler = findViewById(R.id.recyclerExpenses);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expense -> {
            Intent intent = new Intent(this, ExpenseDetailActivity.class);
            intent.putExtra(Constants.EXTRA_EXPENSE_ID, expense.getId());
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        setupSpinner();
        buttonFrom.setOnClickListener(view -> pickDate(true));
        buttonTo.setOnClickListener(view -> pickDate(false));
        loadExpenses();
    }

    @Override
    protected int getSelectedNavItem() {
        return R.id.nav_history;
    }

    private void setupSpinner() {
        List<String> items = new ArrayList<>();
        items.add(getString(R.string.filter_all));
        items.addAll(Arrays.asList(getResources().getStringArray(R.array.categories)));

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, items);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadExpenses();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private String selectedCategory() {
        int position = spinnerCategory.getSelectedItemPosition();
        if (position <= 0) {
            return null;
        }
        return getResources().getStringArray(R.array.categories)[position - 1];
    }

    private void pickDate(boolean isFrom) {
        Calendar calendar = Calendar.getInstance();
        long current = isFrom ? from : to;
        if (current > 0) {
            calendar.setTimeInMillis(current);
        }
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day,
                    isFrom ? 0 : 23, isFrom ? 0 : 59, isFrom ? 0 : 59);
            selected.set(Calendar.MILLISECOND, isFrom ? 0 : 999);
            long timestamp = selected.getTimeInMillis();
            if (isFrom) {
                from = timestamp;
                buttonFrom.setText(DateUtils.formatDate(timestamp));
            } else {
                to = timestamp;
                buttonTo.setText(DateUtils.formatDate(timestamp));
            }
            loadExpenses();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadExpenses() {
        textError.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        expenseService.load(selectedCategory(), from, to, new ExpenseService.Callback<List<Expense>>() {
            @Override
            public void onSuccess(List<Expense> expenses) {
                progress.setVisibility(View.GONE);
                adapter.setExpenses(expenses);
                textEmpty.setVisibility(expenses.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                textError.setText(message);
                textError.setVisibility(View.VISIBLE);
            }
        });
    }
}
