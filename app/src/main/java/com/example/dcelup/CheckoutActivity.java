package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {
    private TextView promoUseButton;
    private TextView promoCancelButton;
    private TextView promoAppliedBadge;
    private boolean promoApplied = false;
    private boolean promoAnimating = false;
    private boolean voucherAlreadyUsed = false;

    private View payCashDot;
    private View payTransferDot;
    private View payWalletDot;
    private TextView tvSummarySubtotalValue;
    private TextView tvSummaryDiscountValue;
    private TextView tvSummaryOngkirValue;
    private TextView tvSummaryTotalValue;
    private TextView tvBottomTotalValue;
    private LinearLayout layoutCheckoutItems;
    private TextView tvCheckoutItemsEmpty;

    private FirebaseUser currentUser;
    private FirebaseFirestore firestore;
    private String selectedPayment = "cash";
    private int subtotal = 0;
    private int discount = 0;
    private int total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.checkoutpage);
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        firestore = FirebaseFirestore.getInstance();

        View back = findViewById(R.id.btnBackCheckout);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }

        View btnBayar = findViewById(R.id.btnBayarSekarang);
        if (btnBayar != null) {
            btnBayar.setOnClickListener(v -> startPaymentFlow());
        }

        bindPromoViews();
        bindPaymentViews();
        bindSummaryViews();
        loadUserVoucherState();
        loadCheckoutDraft();
        loadCartItems();
    }

    private void bindPromoViews() {
        promoUseButton = findViewById(R.id.btnPromoUse);
        promoCancelButton = findViewById(R.id.btnPromoCancel);
        promoAppliedBadge = findViewById(R.id.tvPromoApplied);

        if (promoUseButton != null) {
            promoUseButton.setOnClickListener(v -> {
                if (voucherAlreadyUsed) {
                    Toast.makeText(this, "Voucher order pertama sudah pernah dipakai", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (promoAnimating || promoApplied) return;
                promoApplied = true;
                applyPromoState();
                persistDraft();
                recalcSummary();
            });
        }
        if (promoCancelButton != null) {
            promoCancelButton.setOnClickListener(v -> {
                if (promoAnimating || !promoApplied) return;
                promoApplied = false;
                applyPromoState();
                persistDraft();
                recalcSummary();
            });
        }
    }

    private void loadUserVoucherState() {
        if (currentUser == null) return;

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    Boolean used = snapshot.getBoolean("firstOrderVoucherUsed");
                    voucherAlreadyUsed = used != null && used;
                    if (voucherAlreadyUsed) {
                        promoApplied = false;
                        applyPromoState();
                        recalcSummary();
                    }
                });
    }

    private void applyPromoState() {
        if (promoUseButton == null || promoCancelButton == null || promoAppliedBadge == null) return;

        if (voucherAlreadyUsed) {
            promoUseButton.setVisibility(View.VISIBLE);
            promoUseButton.setText("Sudah dipakai");
            promoUseButton.setAlpha(0.5f);
            promoCancelButton.setVisibility(View.GONE);
            promoAppliedBadge.setVisibility(View.GONE);
            return;
        }

        promoUseButton.setAlpha(1f);
        promoUseButton.setText("Gunakan");
        promoAnimating = true;

        if (promoApplied) {
            animateHide(promoUseButton);
            animateShow(promoCancelButton, 30);
            animateShow(promoAppliedBadge, 70);
        } else {
            animateHide(promoCancelButton);
            animateHide(promoAppliedBadge);
            animateShow(promoUseButton, 40);
        }
        promoUseButton.postDelayed(() -> promoAnimating = false, 260);
    }

    private void animateShow(View view, long delayMs) {
        if (view == null) return;
        view.animate().cancel();
        view.setVisibility(View.VISIBLE);
        view.setAlpha(0f);
        view.setTranslationY(4f);
        view.setScaleX(0.96f);
        view.setScaleY(0.96f);
        view.animate()
                .setStartDelay(delayMs)
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .start();
    }

    private void animateHide(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        view.animate().cancel();
        view.animate()
                .alpha(0f)
                .translationY(-2f)
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(150)
                .withEndAction(() -> {
                    view.setVisibility(View.GONE);
                    view.setAlpha(1f);
                    view.setTranslationY(0f);
                    view.setScaleX(1f);
                    view.setScaleY(1f);
                })
                .start();
    }

    private void bindPaymentViews() {
        payCashDot = findViewById(R.id.dotPayCash);
        payTransferDot = findViewById(R.id.dotPayTransfer);
        payWalletDot = findViewById(R.id.dotPayWallet);

        View rowCash = findViewById(R.id.rowPayCash);
        View rowTransfer = findViewById(R.id.rowPayTransfer);
        View rowWallet = findViewById(R.id.rowPayWallet);

        if (rowCash != null) rowCash.setOnClickListener(v -> selectPayment("cash"));
        if (rowTransfer != null) rowTransfer.setOnClickListener(v -> selectPayment("transfer"));
        if (rowWallet != null) rowWallet.setOnClickListener(v -> selectPayment("wallet"));
    }

    private void selectPayment(String paymentMethod) {
        if (payCashDot == null || payTransferDot == null || payWalletDot == null) return;
        selectedPayment = paymentMethod;
        payCashDot.setBackgroundResource("cash".equals(paymentMethod) ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
        payTransferDot.setBackgroundResource("transfer".equals(paymentMethod) ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
        payWalletDot.setBackgroundResource("wallet".equals(paymentMethod) ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
        persistDraft();
    }

    private void bindSummaryViews() {
        tvSummarySubtotalValue = findViewById(R.id.tvSummarySubtotalValue);
        tvSummaryDiscountValue = findViewById(R.id.tvSummaryDiscountValue);
        tvSummaryOngkirValue = findViewById(R.id.tvSummaryOngkirValue);
        tvSummaryTotalValue = findViewById(R.id.tvSummaryTotalValue);
        tvBottomTotalValue = findViewById(R.id.tvBottomTotalValue);
        layoutCheckoutItems = findViewById(R.id.layoutCheckoutItems);
        tvCheckoutItemsEmpty = findViewById(R.id.tvCheckoutItemsEmpty);
    }

    private void loadCheckoutDraft() {
        if (currentUser == null) return;
        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("checkout_draft")
                .document("current")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || !snapshot.exists()) {
                        selectPayment("cash");
                        applyPromoState();
                        recalcSummary();
                        return;
                    }
                    Boolean savedPromo = snapshot.getBoolean("promoApplied");
                    String savedPayment = snapshot.getString("paymentMethod");
                    promoApplied = savedPromo != null && savedPromo;
                    if (voucherAlreadyUsed) promoApplied = false;
                    selectPayment(savedPayment == null ? "cash" : savedPayment);
                    applyPromoState();
                    recalcSummary();
                });
    }

    private void loadCartItems() {
        if (currentUser == null) {
            Toast.makeText(this, "Silakan login dulu", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, SignInActivity.class));
            finish();
            return;
        }

        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("cart")
                .orderBy("createdAt")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    renderCartItems(querySnapshot);
                    recalcSummary();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal ambil keranjang", Toast.LENGTH_SHORT).show());
    }

    private void renderCartItems(QuerySnapshot querySnapshot) {
        if (layoutCheckoutItems == null) return;
        layoutCheckoutItems.removeAllViews();
        subtotal = 0;

        if (querySnapshot == null || querySnapshot.isEmpty()) {
            if (tvCheckoutItemsEmpty != null) tvCheckoutItemsEmpty.setVisibility(View.VISIBLE);
            return;
        }
        if (tvCheckoutItemsEmpty != null) tvCheckoutItemsEmpty.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        boolean first = true;
        for (QueryDocumentSnapshot doc : querySnapshot) {
            View row = inflater.inflate(R.layout.row_checkout_cart_item, layoutCheckoutItems, false);
            TextView title = row.findViewById(R.id.tvItemTitle);
            TextView subtitle = row.findViewById(R.id.tvItemSubtitle);
            TextView price = row.findViewById(R.id.tvItemPrice);
            View btnMinus = row.findViewById(R.id.btnItemMinus);
            View btnDelete = row.findViewById(R.id.btnItemDelete);

            String name = safe(doc.getString("menuName"), "Menu D'Celup");
            String flavor = safe(doc.getString("flavor"), "Original");
            String note = safe(doc.getString("note"), "");
            int qty = toInt(doc.getLong("qty"), 1);
            int lineTotal = toInt(doc.getLong("lineTotal"), 0);
            int unitPrice = toInt(doc.getLong("unitPrice"), 0);
            subtotal += lineTotal;

            title.setText(name + " x" + qty);
            subtitle.setText(note.isEmpty() ? flavor : flavor + " • " + note);
            price.setText(formatRupiah(lineTotal));

            String docId = doc.getId();
            if (btnMinus != null) btnMinus.setOnClickListener(v -> reduceCartItem(docId, qty, unitPrice));
            if (btnDelete != null) btnDelete.setOnClickListener(v -> deleteCartItem(docId));

            if (!first) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        (int) getResources().getDisplayMetrics().density
                );
                params.topMargin = dp(10);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(0xFFE6E6E6);
                layoutCheckoutItems.addView(divider);
            }
            layoutCheckoutItems.addView(row);
            first = false;
        }
    }

    private void reduceCartItem(String docId, int currentQty, int unitPrice) {
        if (currentUser == null || docId == null || docId.trim().isEmpty()) return;
        if (currentQty <= 1) {
            deleteCartItem(docId);
            return;
        }

        int newQty = currentQty - 1;
        int newLineTotal = unitPrice * newQty;
        Map<String, Object> updates = new HashMap<>();
        updates.put("qty", newQty);
        updates.put("lineTotal", newLineTotal);
        updates.put("updatedAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("cart")
                .document(docId)
                .update(updates)
                .addOnSuccessListener(unused -> loadCartItems())
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal kurangi item", Toast.LENGTH_SHORT).show());
    }

    private void deleteCartItem(String docId) {
        if (currentUser == null || docId == null || docId.trim().isEmpty()) return;
        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("cart")
                .document(docId)
                .delete()
                .addOnSuccessListener(unused -> loadCartItems())
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal hapus item", Toast.LENGTH_SHORT).show());
    }

    private void recalcSummary() {
        discount = promoApplied ? (int) Math.round(subtotal * 0.1) : 0;
        total = Math.max(0, subtotal - discount);

        if (tvSummarySubtotalValue != null) tvSummarySubtotalValue.setText(formatRupiah(subtotal));
        if (tvSummaryDiscountValue != null) tvSummaryDiscountValue.setText(discount > 0 ? "- " + formatRupiah(discount) : "- Rp 0");
        if (tvSummaryOngkirValue != null) tvSummaryOngkirValue.setText("Gratis");
        if (tvSummaryTotalValue != null) tvSummaryTotalValue.setText(formatRupiah(total));
        if (tvBottomTotalValue != null) tvBottomTotalValue.setText(formatRupiah(total));
    }

    private void persistDraft() {
        if (currentUser == null) return;
        Map<String, Object> draft = new HashMap<>();
        draft.put("promoApplied", promoApplied && !voucherAlreadyUsed);
        draft.put("paymentMethod", selectedPayment);
        draft.put("updatedAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("checkout_draft")
                .document("current")
                .set(draft);
    }

    private void startPaymentFlow() {
        if (currentUser == null) return;
        if (subtotal <= 0) {
            Toast.makeText(this, "Keranjang masih kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> paymentPayload = new HashMap<>();
        paymentPayload.put("status", "processing");
        paymentPayload.put("subtotal", subtotal);
        paymentPayload.put("discount", discount);
        paymentPayload.put("total", total);
        paymentPayload.put("paymentMethod", selectedPayment);
        paymentPayload.put("promoApplied", promoApplied && !voucherAlreadyUsed);
        paymentPayload.put("createdAt", System.currentTimeMillis());

        firestore.collection("users")
                .document(currentUser.getUid())
                .collection("payment_process")
                .document("current")
                .set(paymentPayload)
                .addOnSuccessListener(unused -> {
                    if (promoApplied && !voucherAlreadyUsed) {
                        firestore.collection("users")
                                .document(currentUser.getUid())
                                .update("firstOrderVoucherUsed", true);
                    }
                    Intent intent = new Intent(this, PaymentProcessActivity.class);
                    intent.putExtra("subtotal", subtotal);
                    intent.putExtra("discount", discount);
                    intent.putExtra("total", total);
                    intent.putExtra("paymentMethod", selectedPayment);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal memproses pembayaran", Toast.LENGTH_SHORT).show());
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

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        return value.trim();
    }
}
