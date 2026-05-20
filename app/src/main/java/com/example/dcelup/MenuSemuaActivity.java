package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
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

public class MenuSemuaActivity extends AppCompatActivity {
    private GridLayout gridMenus;
    private FirebaseFirestore firestore;
    private EditText etSearchMenu;
    private final List<MenuItemModel> allMenus = new ArrayList<>();
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menupage_semua);
        gridMenus = findViewById(R.id.gridMenus);
        etSearchMenu = findViewById(R.id.etSearchMenu);
        firestore = FirebaseFirestore.getInstance();
        setupTitle();
        setupClicks();
        setupSearch();
        applyInitialQueryFromIntent();
        loadProductsFromFirestore();
    }

    @Override
    protected void onResume() {
        super.onResume();
        CartBadgeHelper.bind(this, R.id.tvCartBadge);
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
        if (etSearchMenu == null) {
            return;
        }
        etSearchMenu.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim();
                renderFilteredMenus();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void applyInitialQueryFromIntent() {
        String incomingQuery = getIntent().getStringExtra(MenuSearchHelper.EXTRA_SEARCH_QUERY);
        if (incomingQuery == null || incomingQuery.trim().isEmpty()) {
            return;
        }
        searchQuery = incomingQuery.trim();
        if (etSearchMenu != null) {
            etSearchMenu.setText(searchQuery);
            etSearchMenu.setSelection(searchQuery.length());
        }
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

    private void loadProductsFromFirestore() {
        firestore.collection("products")
                .whereEqualTo("status", "active")
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot == null || snapshot.isEmpty()) {
                        allMenus.clear();
                        renderFilteredMenus();
                        return;
                    }
                    allMenus.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        MenuItemModel item = doc.toObject(MenuItemModel.class);
                        if (item == null) {
                            continue;
                        }
                        item.id = doc.getId();
                        allMenus.add(item);
                    }
                    renderFilteredMenus();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gagal ambil data produk", Toast.LENGTH_SHORT).show());
    }

    private void renderFilteredMenus() {
        if (gridMenus == null) {
            return;
        }
        gridMenus.removeAllViews();

        List<MenuItemModel> items = filterMenus(searchQuery);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (MenuItemModel item : items) {
            View card = inflater.inflate(R.layout.item_menu_dynamic, gridMenus, false);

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

            gridMenus.addView(card);
        }
    }

    private List<MenuItemModel> filterMenus(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(allMenus);
        }

        String q = query.trim().toLowerCase();
        List<MenuItemModel> filtered = new ArrayList<>();
        for (MenuItemModel item : allMenus) {
            String name = safe(item.name, "").toLowerCase();
            String category = safe(item.category, "").toLowerCase();
            if (name.contains(q) || category.contains(q)) {
                filtered.add(item);
            }
        }
        return filtered;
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
}
