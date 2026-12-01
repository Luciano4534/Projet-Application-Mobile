package com.kajio.moneytrack.base;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.activities.AddExpenseActivity;
import com.kajio.moneytrack.activities.HistoryActivity;
import com.kajio.moneytrack.activities.MainActivity;
import com.kajio.moneytrack.activities.ProfileActivity;

public class BaseNavActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(this::onNavigationItemSelected);
            bottomNav.setSelectedItemId(getSelectedNavItem());
        }
    }

    protected int getSelectedNavItem() {
        return R.id.nav_home;
    }

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == getSelectedNavItem()) {
            return true;
        }
        Class<?> target = null;
        if (itemId == R.id.nav_home) {
            target = MainActivity.class;
        } else if (itemId == R.id.nav_history) {
            target = HistoryActivity.class;
        } else if (itemId == R.id.nav_add) {
            target = AddExpenseActivity.class;
        } else if (itemId == R.id.nav_profile) {
            target = ProfileActivity.class;
        }
        if (target != null) {
            startActivity(new Intent(this, target));
            return true;
        }
        return false;
    }
}
