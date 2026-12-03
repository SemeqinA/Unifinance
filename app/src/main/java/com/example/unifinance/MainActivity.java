package com.example.unifinance;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int foodLimit = 15000;
        int transportLimit = 5000;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottom_nav);

        // стартовый экран
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, new HomeFragment())
                .commit();

        nav.setOnItemSelectedListener(item -> {

            Fragment selected = null;

            if (item.getItemId() == R.id.nav_home) {
                selected = new HomeFragment();
            } else if (item.getItemId() == R.id.nav_income) {
                selected = new IncomeFragment();
            } else if (item.getItemId() == R.id.nav_expense) {
                selected = new ExpenseFragment();
            } else if (item.getItemId() == R.id.nav_budget) {
                selected = new BudgetFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                selected = new ProfileFragment();
            }else if (item.getItemId() == R.id.nav_budget) {
                selected = new BudgetFragment();
            }else if (item.getItemId() == R.id.nav_income) {
                selected = new IncomeFragment();
            }else if (item.getItemId() == R.id.nav_expense) {
                selected = new ExpenseFragment();
            }else if (item.getItemId() == R.id.nav_profile) {
                selected = new ProfileFragment();
            }

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, selected)
                    .commit();

            return true;

        });
    }
}