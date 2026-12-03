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

public class ExpenseFragment extends Fragment {

    private LinearLayout container;
    private TextView tvTotal;

    private ArrayList<Operation> operations = new ArrayList<>();

    public ExpenseFragment() {
        super(R.layout.fragment_expense);
    }

    @Override
    public void onViewCreated(@Nullable View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        container = view.findViewById(R.id.expense_container);
        tvTotal = view.findViewById(R.id.tv_total_expense);

        Button btnAdd = view.findViewById(R.id.btn_add_expense);
        btnAdd.setOnClickListener(v -> showDialog());

        loadData();
    }

    private void loadData() {

        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        float expense = prefs.getFloat("expense", 0f);
        tvTotal.setText((int) expense + " ₽");

        String json = prefs.getString("operations", null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Operation>>() {}.getType();
            operations = gson.fromJson(json, type);
        }

        container.removeAllViews();

        for (Operation op : operations) {
            if (!op.isIncome) {
                addItem(op);
            }
        }
    }

    private void addItem(Operation op) {

        View item = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_operation, container, false);

        TextView title = item.findViewById(R.id.tv_title);
        TextView date = item.findViewById(R.id.tv_date);
        TextView amount = item.findViewById(R.id.tv_amount);
        ImageView icon = item.findViewById(R.id.img_icon);

        title.setText(op.category);
        date.setText("Сейчас");

        amount.setText("-" + op.amount + " ₽");
        amount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));

        icon.setImageResource(getIcon(op.category));

        container.addView(item, 0);
    }

    private int getIcon(String category) {
        switch (category) {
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

    private void showDialog() {

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add, null);

        EditText etAmount = view.findViewById(R.id.et_amount);
        Spinner spinner = view.findViewById(R.id.spinner_category);
        TextView title = view.findViewById(R.id.tv_title_dialog);

        title.setText("Добавить расход");

        String[] categories = {
                "Продукты", "Транспорт", "Развлечения",
                "Одежда", "Здоровье", "Кафе", "Прочее"
        };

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

            String amountStr = etAmount.getText().toString().trim();

            if (amountStr.isEmpty()) {
                etAmount.setError("Введите сумму");
                return;
            }

            String category = spinner.getSelectedItem().toString();

            addExpense(amountStr, category);
            dialog.dismiss();
        });

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(android.R.color.holo_red_dark));
    }

    private void addExpense(String amountStr, String category) {

        double amount;

        try {
            amount = Double.parseDouble(amountStr);
        } catch (Exception e) {
            return;
        }

        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        float currentExpense = prefs.getFloat("expense", 0f);
        float newExpense = (float) (currentExpense + amount);

        String json = prefs.getString("operations", null);

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Operation>>() {}.getType();

        ArrayList<Operation> ops = json != null
                ? gson.fromJson(json, type)
                : new ArrayList<>();

        ops.add(new Operation(category, amountStr, false));

        prefs.edit()
                .putFloat("expense", newExpense)
                .putString("operations", gson.toJson(ops))
                .apply();

        loadData();
    }
}