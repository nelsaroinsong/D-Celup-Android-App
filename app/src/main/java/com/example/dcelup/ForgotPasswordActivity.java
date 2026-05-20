package com.example.dcelup;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.forgotpasswordpage);

        etEmail = findViewById(R.id.etForgotEmail);
        firebaseAuth = FirebaseAuth.getInstance();
        setupClicks();
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackForgot);
        View send = findViewById(R.id.btnKirimReset);

        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
        if (send != null) {
            send.setOnClickListener(v -> sendReset());
        }
    }

    private void sendReset() {
        if (etEmail == null) {
            return;
        }
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        if (email.isEmpty()) {
            etEmail.setError("Email wajib diisi");
            return;
        }
        View btnReset = findViewById(R.id.btnKirimReset);
        if (btnReset != null) {
            btnReset.setEnabled(false);
        }

        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (btnReset != null) {
                        btnReset.setEnabled(true);
                    }

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Link reset dikirim ke email", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    String message = task.getException() != null
                            ? task.getException().getMessage()
                            : "Gagal kirim link reset";
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                });
    }
}
