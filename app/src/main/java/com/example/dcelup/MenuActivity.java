package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuActivity extends AppCompatActivity {
    private GridLayout gridMenusAyam;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menupage);
        gridMenusAyam = findViewById(R.id.gridMenusAyam);
        firestore = FirebaseFirestore.getInstance();
        setupTitle();
        setupClicks();
        setupSearch();
        loadAyamMenus();
    }

    private void setupTitle() {
        TextView titleView = findViewById(R.id.tvMenuTitle);
        TitleStyleHelper.setTitleWithRedWord(titleView, "Semua Menu D'Celup", "Menu");
    }

    private void setupClicks() {
        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);
        setClick(R.id.catSemua, MenuSemuaActivity.class);
        setClick(R.id.catAyam, MenuActivity.class);
        setClick(R.id.catPaket, MenuPaketActivity.class);
        setClick(R.id.catExtra, MenuExtraActivity.class);
        setClick(R.id.catMinuman, MenuMinumanActivity.class);
        setClick(R.id.cartButton, CheckoutActivity.class);
    }

    private void setupSearch() {
        MenuSearchHelper.bindSubmitToMenuSemua(this, R.id.etSearchMenu);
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

    public void openDetailMenu(View view) {
        startActivity(new Intent(this, DetailMenuActivity.class));
    }

    private void loadAyamMenus() {
        firestore.collection("products")
                .whereEqualTo("status", "active")
                .whereEqualTo("category", "Ayam")
                .get()
                .addOnSuccessListener(this::renderAyamMenus)
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal ambil menu ayam", Toast.LENGTH_SHORT).show());
    }

    private void renderAyamMenus(QuerySnapshot snapshot) {
        if (gridMenusAyam == null) {
            return;
        }
        gridMenusAyam.removeAllViews();

        List<MenuItemModel> items = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            MenuItemModel item = doc.toObject(MenuItemModel.class);
            if (item == null) {
                continue;
            }
            item.id = doc.getId();
            items.add(item);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (MenuItemModel item : items) {
            View card = inflater.inflate(R.layout.item_menu_dynamic, gridMenusAyam, false);

            TextView tvName = card.findViewById(R.id.tvMenuName);
            TextView tvCategory = card.findViewById(R.id.tvMenuCategory);
            TextView tvPrice = card.findViewById(R.id.tvMenuPrice);
            ImageView img = card.findViewById(R.id.imgMenu);
            View btnAdd = card.findViewById(R.id.btnAddMenu);

            tvName.setText(safe(item.name, "Menu D'Celup"));
            tvCategory.setText(safe(item.category, "-"));
            tvPrice.setText(resolvePriceText(item));
            img.setImageResource(resolveDrawable(item.imageName));

            View.OnClickListener openDetail = v -> {
                Intent intent = new Intent(this, DetailMenuActivity.class);
                intent.putExtra("menu_name", safe(item.name, "Menu D'Celup"));
                intent.putExtra("menu_price", resolvePriceText(item));
                startActivity(intent);
            };
            card.setOnClickListener(openDetail);
            btnAdd.setOnClickListener(openDetail);

            gridMenusAyam.addView(card);
        }
    }

    private int resolveDrawable(String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            return R.drawable.dcelup_logo;
        }
        int id = getResources().getIdentifier(imageName.trim(), "drawable", getPackageName());
        return id != 0 ? id : R.drawable.dcelup_logo;
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private String resolvePriceText(MenuItemModel item) {
        if (item == null) {
            return "Rp -";
        }
        if (item.price != null) {
            NumberFormat format = NumberFormat.getNumberInstance(new Locale("id", "ID"));
            return "Rp " + format.format(item.price.longValue());
        }
        return safe(item.priceText, "Rp -");
    }

    @Override
    protected void onResume() {
        super.onResume();
        CartBadgeHelper.bind(this, R.id.tvCartBadge);
    }
}




