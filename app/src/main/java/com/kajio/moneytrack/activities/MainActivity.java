package com.kajio.moneytrack.activities;

import android.os.Bundle;
import com.kajio.moneytrack.R;
import com.kajio.moneytrack.base.BaseNavActivity;

public class MainActivity extends BaseNavActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    @Override
    protected int getSelectedNavItem() {
        return R.id.nav_home;
    }
}
