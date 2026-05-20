package com.example.dcelup;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentSuccessActivity extends AppCompatActivity {
    private String orderCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.payment_success);
        bindData();
        setupActions();
    }

    private void bindData() {
        int subtotal = getIntent().getIntExtra("subtotal", 0);
        int discount = getIntent().getIntExtra("discount", 0);
        int total = getIntent().getIntExtra("total", 0);
        String paymentMethod = normalizePaymentMethod(getIntent().getStringExtra("paymentMethod"));

        TextView tvSubtotal = findViewById(R.id.tvSuccessSubtotalValue);
        TextView tvDiscount = findViewById(R.id.tvSuccessDiscountValue);
        TextView tvTotal = findViewById(R.id.tvSuccessTotalValue);
        TextView tvMethod = findViewById(R.id.tvSuccessMethodValue);
        TextView tvTime = findViewById(R.id.tvSuccessTimeValue);
        TextView tvCode = findViewById(R.id.tvSuccessOrderCode);

        String time = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                .format(new Date());
        orderCode = "#DC-" + new SimpleDateFormat("ddMMyy-HHmm", Locale.US).format(new Date());

        if (tvSubtotal != null) tvSubtotal.setText(formatRupiah(subtotal));
        if (tvDiscount != null) tvDiscount.setText("- " + formatRupiah(discount));
        if (tvTotal != null) tvTotal.setText(formatRupiah(total));
        if (tvMethod != null) tvMethod.setText(paymentMethod);
        if (tvTime != null) tvTime.setText(time);
        if (tvCode != null) tvCode.setText(orderCode);
    }

    private void setupActions() {
        TextView copy = findViewById(R.id.btnCopyOrderCode);
        TextView detail = findViewById(R.id.btnSuccessDetail);
        TextView home = findViewById(R.id.btnSuccessHome);

        if (copy != null) {
            copy.setOnClickListener(v -> copyOrderCode());
        }
        if (detail != null) {
            detail.setOnClickListener(v -> {
                Intent intent = new Intent(this, DetailPesananActivity.class);
                String orderId = getIntent().getStringExtra("orderId");
                if (orderId != null) {
                    intent.putExtra("orderId", orderId);
                }
                startActivity(intent);
            });
        }
        if (home != null) {
            home.setOnClickListener(v -> {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }
    }

    private void copyOrderCode() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("order_code", orderCode));
        Toast.makeText(this, "Kode pesanan disalin", Toast.LENGTH_SHORT).show();
    }

    private String normalizePaymentMethod(String paymentMethod) {
        if ("transfer".equals(paymentMethod)) return "Transfer Bank";
        if ("wallet".equals(paymentMethod)) return "E-Wallet";
        return "Cash";
    }

    private String formatRupiah(int value) {
        String formatted = String.format(Locale.US, "%,d", value).replace(',', '.');
        return "Rp " + formatted;
    }
}
