package com.example.dcelup;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.EditText;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DetailMenuActivity extends AppCompatActivity {
    private int quantity = 1;
    private String selectedFlavor = "Original";
    private int selectedFlavorExtra = 0;
    private int basePrice = 25000;
    private String menuName = "Ayam Goreng Celup";

    private TextView tvProductName;
    private TextView tvTotalPrice;
    private EditText etMenuNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detail_menu);
        bindViews();
        readIntentData();
        renderTotalPrice();

        ImageView backButton = findViewById(R.id.btnBackDetail);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        setupFlavorSelection();
        setupQuantity();
        setupCheckoutButton();
    }

    private void bindViews() {
        tvProductName = findViewById(R.id.tvDetailProductName);
        tvTotalPrice = findViewById(R.id.tvDetailTotalPrice);
        etMenuNote = findViewById(R.id.etMenuNote);
    }

    private void readIntentData() {
        Intent intent = getIntent();
        if (intent == null) {
            return;
        }

        String incomingName = intent.getStringExtra("menu_name");
        String incomingPriceText = intent.getStringExtra("menu_price");

        if (incomingName != null && !incomingName.trim().isEmpty()) {
            menuName = incomingName.trim();
        }
        if (incomingPriceText != null && !incomingPriceText.trim().isEmpty()) {
            basePrice = parseRupiah(incomingPriceText);
        }

        if (tvProductName != null) {
            tvProductName.setText(menuName);
        }
    }

    private void setupFlavorSelection() {
        View dotOriginal = findViewById(R.id.dotFlavorOriginal);
        View dotSpicy = findViewById(R.id.dotFlavorSpicy);
        View dotExtraSauce = findViewById(R.id.dotFlavorExtraSauce);

        View rowOriginal = findViewById(R.id.flavorRowOriginal);
        View rowSpicy = findViewById(R.id.flavorRowSpicy);
        View rowExtraSauce = findViewById(R.id.flavorRowExtraSauce);

        View.OnClickListener selectOriginal = v -> selectFlavor("Original", 0, dotOriginal, dotSpicy, dotExtraSauce);
        View.OnClickListener selectSpicy = v -> selectFlavor("Spicy", 2000, dotSpicy, dotOriginal, dotExtraSauce);
        View.OnClickListener selectExtraSauce = v -> selectFlavor("Extra Sauce", 3000, dotExtraSauce, dotOriginal, dotSpicy);

        if (rowOriginal != null) rowOriginal.setOnClickListener(selectOriginal);
        if (rowSpicy != null) rowSpicy.setOnClickListener(selectSpicy);
        if (rowExtraSauce != null) rowExtraSauce.setOnClickListener(selectExtraSauce);
        if (dotOriginal != null) dotOriginal.setOnClickListener(selectOriginal);
        if (dotSpicy != null) dotSpicy.setOnClickListener(selectSpicy);
        if (dotExtraSauce != null) dotExtraSauce.setOnClickListener(selectExtraSauce);

        selectFlavor("Original", 0, dotOriginal, dotSpicy, dotExtraSauce);
    }

    private void selectFlavor(String flavor, int extra, View selected, View other1, View other2) {
        selectedFlavor = flavor;
        selectedFlavorExtra = extra;
        if (selected != null) selected.setBackgroundResource(R.drawable.bg_radio_selected_red);
        if (other1 != null) other1.setBackgroundResource(R.drawable.bg_radio_unselected_gray);
        if (other2 != null) other2.setBackgroundResource(R.drawable.bg_radio_unselected_gray);
        renderTotalPrice();
    }

    private void setupQuantity() {
        TextView minus = findViewById(R.id.btnQtyMinus);
        TextView plus = findViewById(R.id.btnQtyPlus);
        TextView qty = findViewById(R.id.tvQtyValue);

        updateQtyText(qty);

        if (plus != null) {
            plus.setOnClickListener(v -> {
                quantity += 1;
                updateQtyText(qty);
                renderTotalPrice();
            });
        }

        if (minus != null) {
            minus.setOnClickListener(v -> {
                if (quantity > 1) {
                    quantity -= 1;
                }
                updateQtyText(qty);
                renderTotalPrice();
            });
        }
    }

    private void updateQtyText(TextView qtyView) {
        if (qtyView != null) {
            qtyView.setText(String.valueOf(quantity));
        }
    }

    private void setupCheckoutButton() {
        TextView checkout = findViewById(R.id.btnToCheckout);
        if (checkout != null) {
            checkout.setOnClickListener(v -> addToCartAndOpenCheckout());
        }
    }

    private void addToCartAndOpenCheckout() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Silakan login dulu", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, SignInActivity.class));
            return;
        }

        int unitPrice = basePrice + selectedFlavorExtra;
        int lineTotal = unitPrice * quantity;
        String note = etMenuNote != null && etMenuNote.getText() != null ? etMenuNote.getText().toString().trim() : "";

        Map<String, Object> item = new HashMap<>();
        item.put("menuName", menuName);
        item.put("flavor", selectedFlavor);
        item.put("note", note);
        item.put("qty", quantity);
        item.put("unitPrice", unitPrice);
        item.put("lineTotal", lineTotal);
        item.put("createdAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("cart")
                .add(item)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, CheckoutActivity.class));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal tambah ke keranjang", Toast.LENGTH_SHORT).show());
    }

    private void renderTotalPrice() {
        if (tvTotalPrice == null) {
            return;
        }
        int total = (basePrice + selectedFlavorExtra) * quantity;
        tvTotalPrice.setText(formatRupiah(total));
    }

    private int parseRupiah(String value) {
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatRupiah(int value) {
        String formatted = String.format(Locale.US, "%,d", value).replace(',', '.');
        return "Rp " + formatted;
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView title = findViewById(R.id.tvDetailMenuTitle);
        TextView productName = findViewById(R.id.tvDetailProductName);
        Typeface playfair = ResourcesCompat.getFont(this, R.font.playfair_display_regular);
        if (title != null && playfair != null) {
            title.setTypeface(playfair);
        }
        if (productName != null && playfair != null) {
            productName.setTypeface(playfair);
        }
    }
}
