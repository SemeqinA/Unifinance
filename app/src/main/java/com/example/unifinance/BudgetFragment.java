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

public class BudgetFragment extends Fragment {

    private View rootView;

    private TextView tvTotal, tvSpent, tvLeft;
    private ProgressBar progress;

    private double income = 0;
    private double expense = 0;

    public BudgetFragment() {
        super(R.layout.fragment_budget);
    }

    @Override
    public void onViewCreated(@Nullable View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rootView = view;

        tvTotal = view.findViewById(R.id.tv_total_budget);
        tvSpent = view.findViewById(R.id.tv_spent);
        tvLeft = view.findViewById(R.id.tv_left);
        progress = view.findViewById(R.id.progress_budget);

        loadData();
        updateUI();
        loadCategories();
    }

    private void loadData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);

        income = prefs.getFloat("income", 0f);
        expense = prefs.getFloat("expense", 0f);
    }

    private void updateUI() {

        double left = income - expense;

        tvTotal.setText((int) income + " ₽");
        tvSpent.setText("Потрачено: " + (int) expense + " ₽");
        tvLeft.setText("Осталось: " + (int) left + " ₽");

        int percent = income == 0 ? 0 : (int)((expense / income) * 100);
        progress.setProgress(percent);
    }

    private void loadCategories() {

        LinearLayout container = rootView.findViewById(R.id.categories_container);
        container.removeAllViews();

        addCategory(container, "Продукты", R.drawable.food);
        addCategory(container, "Транспорт", R.drawable.transport);
        addCategory(container, "Развлечения", R.drawable.fun);
        addCategory(container, "Одежда", R.drawable.clothes);
        addCategory(container, "Здоровье", R.drawable.health);
        addCategory(container, "Прочее", R.drawable.other);
    }

    private void addCategory(LinearLayout container, String name, int iconRes) {

        View item = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_budget, container, false);

        ImageView icon = item.findViewById(R.id.img_icon);
        TextView tvName = item.findViewById(R.id.tv_name);
        TextView tvAmount = item.findViewById(R.id.tv_amount);
        TextView tvPercent = item.findViewById(R.id.tv_percent);
        ProgressBar progressBar = item.findViewById(R.id.progress);

        double spent = getCategorySpent(name);
        int limit = getLimit(name);

        int percent = limit == 0 ? 0 : (int)((spent / limit) * 100);

        tvName.setText(name);
        tvAmount.setText((int) spent + " / " + limit + " ₽");
        tvPercent.setText(percent + "%");

        progressBar.setProgress(percent);
        icon.setImageResource(iconRes);

        item.setOnClickListener(v -> showLimitDialog(name));

        container.addView(item);
    }

    private double getCategorySpent(String category) {

        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);
        String json = prefs.getString("operations", null);

        if (json == null) return 0;

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Operation>>() {}.getType();
        ArrayList<Operation> ops = gson.fromJson(json, type);

        double sum = 0;

        for (Operation op : ops) {
            if (!op.isIncome && op.category.equals(category)) {
                sum += Double.parseDouble(op.amount);
            }
        }

        return sum;
    }

    private int getLimit(String category) {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);
        return prefs.getInt("limit_" + category, getDefaultLimit(category));
    }

    private int getDefaultLimit(String category) {
        switch (category) {
            case "Продукты": return 15000;
            case "Транспорт": return 5000;
            case "Развлечения": return 5000;
            case "Одежда": return 4000;
            case "Здоровье": return 3000;
            case "Прочее": return 3000;
            default: return 5000;
        }
    }

    private void saveLimit(String category, int value) {
        SharedPreferences prefs = requireContext().getSharedPreferences("finance", 0);
        prefs.edit().putInt("limit_" + category, value).apply();
    }

    private void showLimitDialog(String category) {

        EditText input = new EditText(requireContext());
        input.setHint("Введите лимит");

        new AlertDialog.Builder(requireContext())
                .setTitle("Лимит: " + category)
                .setView(input)
                .setPositiveButton("Сохранить", (dialog, which) -> {

                    String value = input.getText().toString();

                    if (!value.isEmpty()) {
                        try {
                            int limit = Integer.parseInt(value);
                            saveLimit(category, limit);

                            loadData();
                            updateUI();
                            loadCategories();

                        } catch (Exception e) {
                            Toast.makeText(requireContext(), "Ошибка ввода", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}