package com.example.dcelup;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MenuCategoryRenderer {
    private MenuCategoryRenderer() {
    }

    public static void bind(Activity activity, int gridId, String category) {
        GridLayout grid = activity.findViewById(gridId);
        if (grid == null) {
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("products")
                .whereEqualTo("status", "active")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(snapshot -> render(activity, grid, snapshot))
                .addOnFailureListener(e ->
                        Toast.makeText(activity, "Gagal ambil menu " + category, Toast.LENGTH_SHORT).show());
    }

    private static void render(Activity activity, GridLayout grid, QuerySnapshot snapshot) {
        grid.removeAllViews();

        List<MenuItemModel> items = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            MenuItemModel item = doc.toObject(MenuItemModel.class);
            if (item == null) {
                continue;
            }
            item.id = doc.getId();
            items.add(item);
        }

        LayoutInflater inflater = LayoutInflater.from(activity);
        for (MenuItemModel item : items) {
            View card = inflater.inflate(R.layout.item_menu_dynamic, grid, false);

            TextView tvName = card.findViewById(R.id.tvMenuName);
            TextView tvCategory = card.findViewById(R.id.tvMenuCategory);
            TextView tvPrice = card.findViewById(R.id.tvMenuPrice);
            ImageView img = card.findViewById(R.id.imgMenu);
            View btnAdd = card.findViewById(R.id.btnAddMenu);

            tvName.setText(safe(item.name, "Menu D'Celup"));
            tvCategory.setText(safe(item.category, "-"));
            tvPrice.setText(resolvePriceText(item));
            img.setImageResource(resolveDrawable(activity, item.imageName));

            View.OnClickListener openDetail = v -> {
                Intent intent = new Intent(activity, DetailMenuActivity.class);
                intent.putExtra("menu_name", safe(item.name, "Menu D'Celup"));
                intent.putExtra("menu_price", resolvePriceText(item));
                activity.startActivity(intent);
            };
            card.setOnClickListener(openDetail);
            btnAdd.setOnClickListener(openDetail);

            grid.addView(card);
        }
    }

    private static int resolveDrawable(Activity activity, String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            return R.drawable.dcelup_logo;
        }
        int id = activity.getResources().getIdentifier(imageName.trim(), "drawable", activity.getPackageName());
        return id != 0 ? id : R.drawable.dcelup_logo;
    }

    private static String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private static String resolvePriceText(MenuItemModel item) {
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
