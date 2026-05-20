package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {
    private EditText etProfileName;
    private EditText etProfileEmail;
    private EditText etProfilePhone;
    private View btnSaveProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.editprofilepage);
        bindViews();
        setupClicks();
        loadProfile();
    }

    private void bindViews() {
        etProfileName = findViewById(R.id.etProfileName);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfilePhone = findViewById(R.id.etProfilePhone);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackEditProfile);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }

        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> saveProfile());
        }
    }

    private void loadProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        if (etProfileEmail != null && user.getEmail() != null) {
            etProfileEmail.setText(user.getEmail());
        }
        if (etProfileName != null && user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()) {
            etProfileName.setText(user.getDisplayName().trim());
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || !snapshot.exists()) {
                        return;
                    }

                    String name = safe(snapshot.getString("name"));
                    String email = safe(snapshot.getString("email"));
                    String phone = safe(snapshot.getString("phone"));

                    if (etProfileName != null && !name.isEmpty()) {
                        etProfileName.setText(name);
                    }
                    if (etProfileEmail != null && !email.isEmpty()) {
                        etProfileEmail.setText(email);
                    }
                    if (etProfilePhone != null && !phone.isEmpty()) {
                        etProfilePhone.setText(phone);
                    }
                });
    }

    private void saveProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Sesi login tidak ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = read(etProfileName);
        String email = read(etProfileEmail);
        String phone = read(etProfilePhone);

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Nama, email, dan nomor wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setEnabled(false);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("name", name);
        payload.put("email", email);
        payload.put("phone", phone);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .set(payload)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Profil berhasil disimpan", Toast.LENGTH_SHORT).show();
                    if (btnSaveProfile != null) {
                        btnSaveProfile.setEnabled(true);
                    }
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal simpan profil: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    if (btnSaveProfile != null) {
                        btnSaveProfile.setEnabled(true);
                    }
                });
    }

    private String read(EditText editText) {
        if (editText == null || editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    private String safe(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    private void setClick(int id, Class<?> target) {
        View view = findViewById(id);
        if (view != null) {
            view.setOnClickListener(v -> {
                if (!target.equals(getClass())) {
                    startActivity(new Intent(this, target));
                }
            });
        }
    }
}
