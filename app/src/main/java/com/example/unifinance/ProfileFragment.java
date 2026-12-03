package com.example.unifinance;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@Nullable View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout layoutGuest = view.findViewById(R.id.layout_guest);
        LinearLayout layoutUser = view.findViewById(R.id.layout_user);

        Button btnLogin = view.findViewById(R.id.btn_login);
        Button btnRegister = view.findViewById(R.id.btn_register);
        Button btnLogout = view.findViewById(R.id.btn_logout);

        TextView tvName = view.findViewById(R.id.tv_name);
        TextView tvEmail = view.findViewById(R.id.tv_email);
        TextView tvBalance = view.findViewById(R.id.tv_balance);
        TextView tvIncome = view.findViewById(R.id.tv_income);
        TextView tvExpense = view.findViewById(R.id.tv_expense);

        SharedPreferences userPrefs = requireContext().getSharedPreferences("user", 0);
        SharedPreferences financePrefs = requireContext().getSharedPreferences("finance", 0);

        boolean isLogged = userPrefs.getBoolean("isLogged", false);

        if (isLogged) {
            layoutGuest.setVisibility(View.GONE);
            layoutUser.setVisibility(View.VISIBLE);

            tvName.setText(userPrefs.getString("name", ""));
            tvEmail.setText(userPrefs.getString("email", ""));

            float income = financePrefs.getFloat("income", 0f);
            float expense = financePrefs.getFloat("expense", 0f);
            float balance = income - expense;

            tvIncome.setText((int) income + " ₽");
            tvExpense.setText((int) expense + " ₽");
            tvBalance.setText((int) balance + " ₽");

        } else {
            layoutGuest.setVisibility(View.VISIBLE);
            layoutUser.setVisibility(View.GONE);
        }

        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(getContext(), LoginActivity.class))
        );

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(getContext(), RegisterActivity.class))
        );

        btnLogout.setOnClickListener(v -> {

            userPrefs.edit().putBoolean("isLogged", false).apply();

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, new ProfileFragment())
                    .commit();
        });
    }
}