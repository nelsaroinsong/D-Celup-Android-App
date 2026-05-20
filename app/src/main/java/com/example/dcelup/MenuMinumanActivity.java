package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuMinumanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.menupage_minuman);
        setupTitle();
        setupClicks();
        setupSearch();
        MenuCategoryRenderer.bind(this, R.id.gridMenusMinuman, "Minuman");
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

    @Override
    protected void onResume() {
        super.onResume();
        CartBadgeHelper.bind(this, R.id.tvCartBadge);
        MenuCategoryRenderer.bind(this, R.id.gridMenusMinuman, "Minuman");
    }
}

