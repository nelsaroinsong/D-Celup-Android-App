package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class PesananActivity extends AppCompatActivity {
    private String latestOrderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pesananpage);
        setupTitle();
        setupClicks();
        loadLatestOrder();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupTitle();
        CartBadgeHelper.bind(this, R.id.tvCartBadge);
        loadLatestOrder();
    }

    private void setupTitle() {
        TextView titleView = findViewById(R.id.tvPesananTitle);
        TitleStyleHelper.setTitleWithRedWord(titleView, "Pesanan Anda, D'Celup", "Anda");
    }

    private void setupClicks() {
        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);
        setClick(R.id.cartButton, CheckoutActivity.class);

        View btnLihat = findViewById(R.id.btnLihatPesanan);
        if (btnLihat != null) {
            btnLihat.setOnClickListener(v -> {
                Intent intent = new Intent(this, DetailPesananActivity.class);
                if (latestOrderId != null) {
                    intent.putExtra("orderId", latestOrderId);
                }
                startActivity(intent);
            });
        }
    }

    private void loadLatestOrder() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("orders")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || snapshot.isEmpty()) {
                        return;
                    }
                    DocumentSnapshot doc = snapshot.getDocuments().get(0);
                    latestOrderId = doc.getId();
                    String code = safe(doc.getString("orderCode"), "-");
                    Long totalLong = doc.getLong("total");
                    int total = totalLong == null ? 0 : totalLong.intValue();

                    TextView tvCode = findViewById(R.id.tvActiveOrderCode);
                    TextView tvTotal = findViewById(R.id.tvActiveOrderTotal);
                    if (tvCode != null) tvCode.setText("Order " + code);
                    if (tvTotal != null) tvTotal.setText(formatRupiah(total));
                });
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

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private String formatRupiah(int value) {
        String formatted = String.format(java.util.Locale.US, "%,d", value).replace(',', '.');
        return "Rp " + formatted;
    }
}
