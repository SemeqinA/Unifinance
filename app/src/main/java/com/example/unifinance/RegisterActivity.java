package com.example.unifinance;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etName = findViewById(R.id.et_name);
        EditText etEmail = findViewById(R.id.et_email);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnRegister = findViewById(R.id.btn_register);

        btnRegister.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            boolean isValid = true;

            if (name.isEmpty()) {
                etName.setError("Введите имя");
                isValid = false;
            }

            if (email.isEmpty()) {
                etEmail.setError("Введите email");
                isValid = false;
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Неверный формат email");
                isValid = false;
            } else if (!email.contains(".")) {
                etEmail.setError("Email должен содержать домен (.com, .ru и т.д.)");
                isValid = false;
            }

            if (password.isEmpty()) {
                etPassword.setError("Введите пароль");
                isValid = false;
            } else if (password.length() < 5) {
                etPassword.setError("Минимум 5 символов");
                isValid = false;
            }

            if (!isValid) return;

            SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
            prefs.edit()
                    .putString("name", name)
                    .putString("email", email)
                    .putString("password", password)
                    .putBoolean("isLogged", true)
                    .apply();

            Toast.makeText(this, "Регистрация успешна", Toast.LENGTH_SHORT).show();

            finish();
        });
    }
}