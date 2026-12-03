package com.example.unifinance;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private LinearLayout operationsContainer;
    private TextView tvBalance, tvIncome, tvExpense;

    private double balance = 0;
    private double totalIncome = 0;
    private double totalExpense = 0;

    private ArrayList<Operation> operations = new ArrayList<>();

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@Nullable View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvBalance = view.findViewById(R.id.tv_balance);
        tvIncome = view.findViewById(R.id.tv_income);
        tvExpense = view.findViewById(R.id.tv_expense);
        operationsContainer = view.findViewById(R.id.operations_container);

        View btnIncome = view.findViewById(R.id.btn_income);
        View btnExpense = view.findViewById(R.id.btn_expense);

        if (btnIncome != null)
            btnIncome.setOnClickListener(v -> showDialog(true));

        if (btnExpense != null)
            btnExpense.setOnClickListener(v -> showDialog(false));

        Button btnReset = view.findViewById(R.id.btn_reset);
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> showResetDialog());
        }

        loadData();
        loadOperations();
    }

    private void showDialog(boolean isIncome) {

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add, null);

        EditText etAmount = view.findViewById(R.id.et_amount);
        Spinner spinner = view.findViewById(R.id.spinner_category);
        TextView title = view.findViewById(R.id.tv_title_dialog);

        title.setText(isIncome ? "Добавить доход" : "Добавить расход");

        String[] categories;

        if (isIncome) {
            categories = new String[]{
                    "Зарплата", "Фриланс", "Кэшбэк", "Прочие доходы"
            };
        } else {
            categories = new String[]{
                    "Продукты", "Транспорт", "Развлечения",
                    "Одежда", "Здоровье", "Кафе", "Прочее"
            };
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        spinner.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .setPositiveButton("Добавить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setBackgroundDrawable(
                    requireContext().getDrawable(R.drawable.bg_dialog)
            );
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

            String amount = etAmount.getText().toString().trim();

            if (amount.isEmpty()) {
                etAmount.setError("Введите сумму");
                return;
            }

            String category = spinner.getSelectedItem().toString();

            addOperation(isIncome, amount, category);

            dialog.dismiss();
        });

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(R.color.green));

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(getResources().getColor(android.R.color.darker_gray));
    }

    private void addOperation(boolean isIncome, String amountStr, String category) {

        double amount;

        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception e) {
            return;
        }

        if (isIncome) {
            totalIncome += amount;
            balance += amount;
        } else {
            totalExpense += amount;
            balance -= amount;
        }

        updateBalanceUI();

        Operation op = new Operation(category, amountStr, isIncome);

        addOperationToUI(op);
        operations.add(op);

        saveData();
        saveOperations();
    }

    private void updateBalanceUI() {
        tvBalance.setText((int) balance + " ₽");
        tvIncome.setText((int) totalIncome + " ₽");
        tvExpense.setText((int) totalExpense + " ₽");
    }

    private void addOperationToUI(Operation op) {

        View item = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_operation, operationsContainer, false);

        TextView title = item.findViewById(R.id.tv_title);
        TextView date = item.findViewById(R.id.tv_date);
        TextView sum = item.findViewById(R.id.tv_amount);
        ImageView icon = item.findViewById(R.id.img_icon);

        title.setText(op.category);
        date.setText("Сейчас");

        if (op.isIncome) {
            sum.setText("+" + op.amount + " ₽");
            sum.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            sum.setText("-" + op.amount + " ₽");
            sum.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        icon.setImageResource(getCategoryIcon(op.category));

        operationsContainer.addView(item, 0);
    }

    private int getCategoryIcon(String category) {

        switch (category) {
            case "Зарплата": return R.drawable.salary;
            case "Фриланс": return R.drawable.freelance;
            case "Кэшбэк": return R.drawable.cashback;
            case "Прочие доходы": return R.drawable.income;

            case "Продукты": return R.drawable.food;
            case "Транспорт": return R.drawable.transport;
            case "Развлечения": return R.drawable.fun;
            case "Одежда": return R.drawable.clothes;
            case "Здоровье": return R.drawable.health;
            case "Кафе": return R.drawable.cafe;
            case "Прочее": return R.drawable.other;

            default: return R.drawable.other;
        }
    }

    private void saveData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putFloat("balance", (float) balance);
        editor.putFloat("income", (float) totalIncome);
        editor.putFloat("expense", (float) totalExpense);

        editor.apply();
    }

    private void loadData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        balance = prefs.getFloat("balance", 0f);
        totalIncome = prefs.getFloat("income", 0f);
        totalExpense = prefs.getFloat("expense", 0f);

        updateBalanceUI();
    }

    private void saveOperations() {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        Gson gson = new Gson();
        String json = gson.toJson(operations);

        prefs.edit().putString("operations", json).apply();
    }

    private void loadOperations() {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        Gson gson = new Gson();
        String json = prefs.getString("operations", null);

        if (json != null) {
            Type type = new TypeToken<ArrayList<Operation>>() {}.getType();
            operations = gson.fromJson(json, type);

            if (operationsContainer != null)
                operationsContainer.removeAllViews();

            for (Operation op : operations) {
                addOperationToUI(op);
            }
        }
    }

    private void showResetDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Сброс данных")
                .setMessage("Удалить все операции?")
                .setPositiveButton("Да", (d, w) -> resetData())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void resetData() {

        balance = 0;
        totalIncome = 0;
        totalExpense = 0;
        operations.clear();

        updateBalanceUI();

        if (operationsContainer != null)
            operationsContainer.removeAllViews();

        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);
        prefs.edit().clear().apply();
    }
}