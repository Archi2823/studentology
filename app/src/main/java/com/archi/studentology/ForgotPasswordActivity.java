
package com.archi.studentology;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnReset;
    private TextView tvBackToLogin;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        btnReset = findViewById(R.id.btnReset);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnReset.setOnClickListener(v -> sendResetEmail());

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void sendResetEmail() {

        String email = etEmail.getText().toString().trim();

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

        btnReset.setEnabled(false);
        btnReset.setText("Sending...");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    btnReset.setEnabled(true);
                    btnReset.setText("Send Reset Link");

                    if (task.isSuccessful()) {
                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Password reset link sent! Check your email.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {
                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Failed to send reset email. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
