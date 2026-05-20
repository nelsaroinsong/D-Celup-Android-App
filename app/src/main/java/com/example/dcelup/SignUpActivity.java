package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {
    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etPassword;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signuppage);

        etName = findViewById(R.id.etSignupName);
        etEmail = findViewById(R.id.etSignupEmail);
        etPhone = findViewById(R.id.etSignupPhone);
        etPassword = findViewById(R.id.etSignupPassword);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        setupClicks();
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackSignup);
        View daftar = findViewById(R.id.btnDaftar);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
        if (daftar != null) {
            daftar.setOnClickListener(v -> registerUser());
        }
    }

    private void registerUser() {
        String name = getValue(etName);
        String email = getValue(etEmail);
        String phone = getValue(etPhone);
        String password = getValue(etPassword);

        boolean valid = true;
        if (name.isEmpty()) {
            etName.setError("Nama wajib diisi");
            valid = false;
        }
        if (email.isEmpty()) {
            etEmail.setError("Email wajib diisi");
            valid = false;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Nomor HP wajib diisi");
            valid = false;
        }
        if (password.length() < 8) {
            etPassword.setError("Password minimal 8 karakter");
            valid = false;
        }
        if (!valid) {
            return;
        }

        View btnDaftar = findViewById(R.id.btnDaftar);
        if (btnDaftar != null) {
            btnDaftar.setEnabled(false);
        }

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        if (btnDaftar != null) {
                            btnDaftar.setEnabled(true);
                        }
                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Daftar gagal";
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String uid = firebaseAuth.getCurrentUser() != null
                            ? firebaseAuth.getCurrentUser().getUid()
                            : null;
                    if (uid == null) {
                        if (btnDaftar != null) {
                            btnDaftar.setEnabled(true);
                        }
                        Toast.makeText(this, "Akun berhasil dibuat, silakan login", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    Map<String, Object> user = new HashMap<>();
                    user.put("uid", uid);
                    user.put("name", name);
                    user.put("email", email);
                    user.put("phone", phone);
                    user.put("role", "user");
                    user.put("status", "active");
                    user.put("createdAt", FieldValue.serverTimestamp());

                    firestore.collection("users").document(uid).set(user)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Pendaftaran berhasil", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(this, HomeActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                            })
                            .addOnFailureListener(e -> {
                                if (btnDaftar != null) {
                                    btnDaftar.setEnabled(true);
                                }
                                Toast.makeText(this, "Akun dibuat, simpan profil gagal", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(this, HomeActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                            });
                });
    }

    private String getValue(EditText editText) {
        if (editText == null || editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }
}
