package com.example.dcelup;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfilActivity extends AppCompatActivity {
    private View logoutScrim;
    private View logoutSheet;
    private TextView tvProfileInitial;
    private TextView tvProfileName;
    private TextView tvProfileContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profilpage);
        bindViews();
        applyProfileFonts();
        setupClicks();
        setupLogoutSheet();
        loadProfileData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void bindViews() {
        tvProfileInitial = findViewById(R.id.tvProfileInitial);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileContact = findViewById(R.id.tvProfileContact);
    }

    private void applyProfileFonts() {
        Typeface playfair = ResourcesCompat.getFont(this, R.font.playfair_display_regular);
        if (playfair == null) {
            return;
        }

        TextView header = findViewById(R.id.tvProfilHeader);
        if (header != null) {
            header.setTypeface(playfair);
        }
        if (tvProfileName != null) {
            tvProfileName.setTypeface(playfair);
        }
    }

    private void setupClicks() {
        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);
        setClick(R.id.btnEditProfil, EditProfileActivity.class);
        setClick(R.id.rowRiwayatPesanan, RiwayatPesananActivity.class);
        setClick(R.id.rowMetodePembayaran, MetodePembayaranActivity.class);
    }

    private void setupLogoutSheet() {
        logoutScrim = findViewById(R.id.logoutScrim);
        logoutSheet = findViewById(R.id.logoutSheet);
        View rowKeluar = findViewById(R.id.rowKeluar);
        View btnCancel = findViewById(R.id.btnLogoutCancel);
        View btnConfirm = findViewById(R.id.btnLogoutConfirm);

        if (rowKeluar != null) {
            rowKeluar.setOnClickListener(v -> showLogoutSheet());
        }
        if (logoutScrim != null) {
            logoutScrim.setOnClickListener(v -> hideLogoutSheet());
        }
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> hideLogoutSheet());
        }
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    private void loadProfileData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        String fallbackEmail = user.getEmail() != null ? user.getEmail() : "-";
        String fallbackName = user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()
                ? user.getDisplayName().trim()
                : "User";

        renderProfile(fallbackName, fallbackEmail, "");

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || !snapshot.exists()) {
                        return;
                    }

                    String name = safe(snapshot.getString("name"), fallbackName);
                    String email = safe(snapshot.getString("email"), fallbackEmail);
                    String phone = safe(snapshot.getString("phone"), "");
                    renderProfile(name, email, phone);
                });
    }

    private void renderProfile(String name, String email, String phone) {
        if (tvProfileName != null) {
            tvProfileName.setText(name);
        }

        if (tvProfileInitial != null) {
            tvProfileInitial.setText(initialsFromName(name));
        }

        if (tvProfileContact != null) {
            String contact = phone.isEmpty() ? email : email + " - " + phone;
            tvProfileContact.setText(contact);
        }
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private String initialsFromName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        String first = parts[0].substring(0, 1);
        String second = parts[1].substring(0, 1);
        return (first + second).toUpperCase();
    }

    private void showLogoutSheet() {
        if (logoutScrim == null || logoutSheet == null) {
            return;
        }

        logoutScrim.setVisibility(View.VISIBLE);
        logoutScrim.setAlpha(0f);
        logoutSheet.setVisibility(View.VISIBLE);
        logoutSheet.setAlpha(0f);
        logoutSheet.setTranslationY(dp(32));

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            logoutScrim.animate().alpha(1f).setDuration(180).start();
            logoutSheet.animate().alpha(1f).translationY(0f).setDuration(240).start();
        }, 120);
    }

    private void hideLogoutSheet() {
        if (logoutScrim == null || logoutSheet == null || logoutSheet.getVisibility() != View.VISIBLE) {
            return;
        }

        logoutScrim.animate().alpha(0f).setDuration(160).withEndAction(() -> logoutScrim.setVisibility(View.GONE)).start();
        logoutSheet.animate().alpha(0f).translationY(dp(24)).setDuration(180)
                .withEndAction(() -> logoutSheet.setVisibility(View.GONE))
                .start();
    }

    private float dp(int value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    public void onBackPressed() {
        if (logoutSheet != null && logoutSheet.getVisibility() == View.VISIBLE) {
            hideLogoutSheet();
            return;
        }
        super.onBackPressed();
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



