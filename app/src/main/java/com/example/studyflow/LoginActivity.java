package com.example.studyflow;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private boolean registerMode;
    private TextView tvTitle;
    private TextInputLayout tilName, tilPass, tilConfirm;
    private TextInputEditText etName, etPass, etConfirm;
    private Button btnAction, btnSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Session.isLoggedIn(this)) {
            goMain();
            return;
        }

        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginRoot), (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left, s.top, s.right, s.bottom);
            return insets;
        });

        tvTitle = findViewById(R.id.tvTitle);
        tilName = findViewById(R.id.tilName);
        tilPass = findViewById(R.id.tilPass);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etPass = findViewById(R.id.etPass);
        etConfirm = findViewById(R.id.etConfirm);
        btnAction = findViewById(R.id.btnAction);
        btnSwitch = findViewById(R.id.btnSwitch);

        // First launch: no account yet, so start with the register form
        registerMode = !Session.hasAccount(this);
        applyMode();

        btnAction.setOnClickListener(v -> submit());
        btnSwitch.setOnClickListener(v -> {
            registerMode = !registerMode;
            applyMode();
        });
    }

    private void applyMode() {
        tilName.setError(null);
        tilPass.setError(null);
        tilConfirm.setError(null);
        if (registerMode) {
            tvTitle.setText("Create your account");
            tilConfirm.setVisibility(View.VISIBLE);
            btnAction.setText("Create account");
            btnSwitch.setText("Already have an account? Log in");
        } else {
            tvTitle.setText("Welcome back");
            tilConfirm.setVisibility(View.GONE);
            btnAction.setText("Log in");
            btnSwitch.setText("New here? Create account");
        }
    }

    private void submit() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        String pass = etPass.getText() == null ? "" : etPass.getText().toString();
        String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        tilName.setError(null);
        tilPass.setError(null);
        tilConfirm.setError(null);

        if (name.isEmpty()) {
            tilName.setError("Enter your name");
            return;
        }
        if (pass.length() < 4) {
            tilPass.setError("At least 4 characters");
            return;
        }

        if (registerMode) {
            if (Session.hasAccount(this)) {
                Toast.makeText(this, "An account already exists on this phone. Please log in.",
                        Toast.LENGTH_LONG).show();
                registerMode = false;
                applyMode();
                return;
            }
            if (!pass.equals(confirm)) {
                tilConfirm.setError("Passwords do not match");
                return;
            }
            Session.register(this, name, pass);
            goMain();
        } else {
            if (Session.login(this, name, pass)) {
                goMain();
            } else {
                tilPass.setError("Wrong name or password");
            }
        }
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
