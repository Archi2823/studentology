
package com.archi.studentology;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class loginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private CheckBox cbShowPassword;
    private TextView tvForgotPassword, tvRegister;

    private FirebaseAuth mAuth;

    // Admin email
    private static final String ADMIN_EMAIL = "upadhyaysisters53@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        cbShowPassword = findViewById(R.id.cbShowPassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);

        // Login button
        btnLogin.setOnClickListener(v -> loginUser());

        // Show / Hide Password
        cbShowPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
            } else {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
            }

            etPassword.setSelection(etPassword.getText().length());
        });

        // Forgot Password
        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(
                    loginActivity.this,
                    ForgotPasswordActivity.class
            ));
        });

        // Register
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(
                    loginActivity.this,
                    RegisterActivity.class
            ));
        });
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // Email validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        // Password validation
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        // Disable button while logging in
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Firebase login
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                loginActivity.this,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();

                        // Check email for dashboard redirection
                        String loggedInEmail = mAuth.getCurrentUser().getEmail();

                        if (loggedInEmail != null &&
                                loggedInEmail.equalsIgnoreCase(ADMIN_EMAIL)) {

                            // Admin Dashboard
                            openDashboard(AdminDashboardActivity.class);

                        } else {

                            // Student Dashboard for all other users
                            openDashboard(StudentDashboardActivity.class);
                        }

                    } else {

                        // Login failed
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");

                        Toast.makeText(
                                loginActivity.this,
                                "Login failed: " +
                                        (task.getException() != null
                                                ? task.getException().getMessage()
                                                : "Please check your credentials"),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Open dashboard and clear login back stack
    private void openDashboard(Class<?> dashboardClass) {

        Intent intent = new Intent(
                loginActivity.this,
                dashboardClass
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
