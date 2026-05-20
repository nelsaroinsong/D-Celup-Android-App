package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class SignInActivity extends AppCompatActivity {
    private EditText etEmail;
    private EditText etPassword;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signinpage);

        etEmail = findViewById(R.id.etSigninEmail);
        etPassword = findViewById(R.id.etSigninPassword);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        setupClicks();
    }

    private void setupClicks() {
        View btnMasuk = findViewById(R.id.btnMasuk);
        View btnLupaPassword = findViewById(R.id.btnLupaPassword);
        if (btnMasuk != null) {
            btnMasuk.setOnClickListener(v -> tryLogin());
        }
        if (btnLupaPassword != null) {
            btnLupaPassword.setOnClickListener(v ->
                    startActivity(new Intent(this, ForgotPasswordActivity.class))
            );
        }

        setClick(R.id.btnBuatAkun, SignUpActivity.class, false);
    }

    private void tryLogin() {
        if (etEmail == null || etPassword == null) {
            return;
        }

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        boolean valid = true;

        if (email.isEmpty()) {
            etEmail.setError("Email wajib diisi");
            valid = false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi");
            valid = false;
        }

        if (!valid) {
            return;
        }

        View btnMasuk = findViewById(R.id.btnMasuk);
        if (btnMasuk != null) {
            btnMasuk.setEnabled(false);
        }

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (btnMasuk != null) {
                        btnMasuk.setEnabled(true);
                    }

                    if (task.isSuccessful()) {
                        syncUserProfileThenGoHome();
                        return;
                    }

                    String message = task.getException() != null
                            ? task.getException().getMessage()
                            : "Login gagal, cek email/password";
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                });
    }

    private void syncUserProfileThenGoHome() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            goHome();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("uid", user.getUid());
        data.put("email", user.getEmail() != null ? user.getEmail() : "");
        data.put("name", user.getDisplayName() != null ? user.getDisplayName() : "");
        data.put("phone", user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
        data.put("role", "user");
        data.put("status", "active");
        data.put("lastLoginAt", FieldValue.serverTimestamp());
        data.put("createdAt", FieldValue.serverTimestamp());

        firestore.collection("users")
                .document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnCompleteListener(task -> goHome());
    }

    private void goHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void setClick(int id, Class<?> target, boolean clearTask) {
        View view = findViewById(id);
        if (view != null) {
            view.setOnClickListener(v -> {
                Intent intent = new Intent(this, target);
                if (clearTask) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                }
                startActivity(intent);
            });
        }
    }
}
