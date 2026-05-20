package com.example.dcelup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DetailPesananActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detail_pesanan);
        setupClicks();
        loadOrderDetail();
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackOrderDetail);
        View btnHubungiOutlet = findViewById(R.id.btnHubungiOutlet);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
        if (btnHubungiOutlet != null) {
            btnHubungiOutlet.setOnClickListener(v ->
                    startActivity(new android.content.Intent(this, ChatOutletActivity.class))
            );
        }
    }

    private void loadOrderDetail() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String requestedOrderId = getIntent().getStringExtra("orderId");
        if (requestedOrderId != null && !requestedOrderId.trim().isEmpty()) {
            loadByOrderId(user.getUid(), requestedOrderId);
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
                    if (snapshot == null || snapshot.isEmpty()) return;
                    bindOrder(snapshot.getDocuments().get(0));
                });
    }

    private void loadByOrderId(String uid, String orderId) {
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("orders")
                .document(orderId)
                .get()
                .addOnSuccessListener(this::bindOrder);
    }

    private void bindOrder(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return;

        String orderCode = safe(doc.getString("orderCode"), "-");
        String estimate = safe(doc.getString("estimateText"), "Estimasi siap diambil 12 menit lagi");
        int subtotal = toInt(doc.getLong("subtotal"), 0);
        int packaging = toInt(doc.getLong("packagingFee"), 2000);
        int admin = toInt(doc.getLong("adminFee"), 4000);
        int total = toInt(doc.getLong("total"), 0);

        TextView tvCode = findViewById(R.id.tvDetailOrderCode);
        TextView tvEstimate = findViewById(R.id.tvDetailEstimate);
        TextView tvSubtotal = findViewById(R.id.tvDetailSubtotalValue);
        TextView tvPackaging = findViewById(R.id.tvDetailPackagingValue);
        TextView tvAdmin = findViewById(R.id.tvDetailAdminValue);
        TextView tvTotal = findViewById(R.id.tvDetailTotalValue);

        if (tvCode != null) tvCode.setText("Order " + orderCode);
        if (tvEstimate != null) tvEstimate.setText(estimate);
        if (tvSubtotal != null) tvSubtotal.setText(formatRupiah(subtotal));
        if (tvPackaging != null) tvPackaging.setText(formatRupiah(packaging));
        if (tvAdmin != null) tvAdmin.setText(formatRupiah(admin));
        if (tvTotal != null) tvTotal.setText(formatRupiah(total));

        bindItems(doc.get("items"));
    }

    @SuppressWarnings("unchecked")
    private void bindItems(Object itemsObj) {
        LinearLayout container = findViewById(R.id.layoutDetailItems);
        if (container == null) return;
        container.removeAllViews();

        if (!(itemsObj instanceof List)) return;
        List<Map<String, Object>> items = (List<Map<String, Object>>) itemsObj;
        LayoutInflater inflater = LayoutInflater.from(this);
        boolean first = true;
        for (Map<String, Object> item : items) {
            if (!first) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (int) getResources().getDisplayMetrics().density
                );
                params.topMargin = dp(10);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(0xFFECECEC);
                container.addView(divider);
            }

            View row = inflater.inflate(R.layout.row_order_detail_item, container, false);
            TextView title = row.findViewById(R.id.tvOrderItemTitle);
            TextView subtitle = row.findViewById(R.id.tvOrderItemSubtitle);
            TextView price = row.findViewById(R.id.tvOrderItemPrice);

            String name = safe((String) item.get("menuName"), "Menu D'Celup");
            String flavor = safe((String) item.get("flavor"), "Original");
            String note = safe((String) item.get("note"), "");
            int qty = toInt((Long) item.get("qty"), 1);
            int lineTotal = toInt((Long) item.get("lineTotal"), 0);

            title.setText(name + " x" + qty);
            subtitle.setText(note.isEmpty() ? flavor : flavor + ", " + note);
            price.setText(formatRupiah(lineTotal));
            container.addView(row);
            first = false;
        }
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        return value.trim();
    }

    private int toInt(Long value, int fallback) {
        return value == null ? fallback : value.intValue();
    }

    private String formatRupiah(int value) {
        String formatted = String.format(Locale.US, "%,d", value).replace(',', '.');
        return "Rp " + formatted;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
