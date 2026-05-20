package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PaymentProcessActivity extends AppCompatActivity {
    private FirebaseUser user;
    private FirebaseFirestore firestore;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.payment_process);
        user = FirebaseAuth.getInstance().getCurrentUser();
        firestore = FirebaseFirestore.getInstance();
        createOrderAndFinalize();
    }

    private void createOrderAndFinalize() {
        if (user == null) {
            goToSuccess(null);
            return;
        }

        String uid = user.getUid();
        int subtotal = getIntent().getIntExtra("subtotal", 0);
        int discount = getIntent().getIntExtra("discount", 0);
        int total = getIntent().getIntExtra("total", 0);
        String paymentMethod = getIntent().getStringExtra("paymentMethod");
        boolean promoApplied = getIntent().getBooleanExtra("promoApplied", false);
        String orderCode = "#DC-" + new SimpleDateFormat("ddMMyy-HHmm", Locale.US).format(new Date());
        long now = System.currentTimeMillis();

        firestore.collection("users")
                .document(uid)
                .collection("cart")
                .orderBy("createdAt")
                .get()
                .addOnSuccessListener(cartSnapshot -> {
                    List<Map<String, Object>> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : cartSnapshot) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("menuName", doc.getString("menuName"));
                        item.put("flavor", doc.getString("flavor"));
                        item.put("note", doc.getString("note"));
                        item.put("qty", doc.getLong("qty"));
                        item.put("unitPrice", doc.getLong("unitPrice"));
                        item.put("lineTotal", doc.getLong("lineTotal"));
                        items.add(item);
                    }

                    Map<String, Object> order = new HashMap<>();
                    order.put("orderCode", orderCode);
                    order.put("status", "active");
                    order.put("pickupStatus", "Siap Diambil");
                    order.put("estimateText", "Estimasi siap diambil 12 menit lagi");
                    order.put("paymentMethod", paymentMethod == null ? "cash" : paymentMethod);
                    order.put("promoApplied", promoApplied);
                    order.put("subtotal", subtotal);
                    order.put("discount", discount);
                    order.put("packagingFee", 2000);
                    order.put("adminFee", 4000);
                    order.put("total", total);
                    order.put("items", items);
                    order.put("createdAt", now);
                    order.put("updatedAt", now);

                    DocumentReference orderRef = firestore.collection("users")
                            .document(uid)
                            .collection("orders")
                            .document();

                    WriteBatch batch = firestore.batch();
                    batch.set(orderRef, order);

                    for (QueryDocumentSnapshot doc : cartSnapshot) {
                        batch.delete(doc.getReference());
                    }
                    batch.delete(firestore.collection("users")
                            .document(uid)
                            .collection("checkout_draft")
                            .document("current"));
                    Map<String, Object> userMeta = new HashMap<>();
                    userMeta.put("latestOrderId", orderRef.getId());
                    userMeta.put("latestOrderCode", orderCode);
                    userMeta.put("updatedAt", now);
                    batch.set(firestore.collection("users").document(uid), userMeta, SetOptions.merge());

                    batch.commit()
                            .addOnSuccessListener(unused -> goToSuccess(orderRef.getId()))
                            .addOnFailureListener(e -> goToSuccess(orderRef.getId()));
                })
                .addOnFailureListener(e -> goToSuccess(null));

        // Safety net: if Firestore callback hangs/fails silently, keep user moving.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!navigated) {
                goToSuccess(null);
            }
        }, 5000);
    }

    private void goToSuccess(String orderId) {
        if (navigated) {
            return;
        }
        navigated = true;

        int subtotal = getIntent().getIntExtra("subtotal", 0);
        int discount = getIntent().getIntExtra("discount", 0);
        int total = getIntent().getIntExtra("total", 0);
        String paymentMethod = getIntent().getStringExtra("paymentMethod");

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(this, PaymentSuccessActivity.class);
            intent.putExtra("subtotal", subtotal);
            intent.putExtra("discount", discount);
            intent.putExtra("total", total);
            intent.putExtra("paymentMethod", paymentMethod);
            intent.putExtra("orderId", orderId);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }, 1600);
    }
}
