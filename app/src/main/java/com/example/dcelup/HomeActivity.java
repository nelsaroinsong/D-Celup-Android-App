package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.homepage);
        setupTitle();
        setupClicks();
        setupSearch();
    }

    private void setupTitle() {
        TextView titleView = findViewById(R.id.tvHomeTitle);
        TitleStyleHelper.setTitleWithRedWord(titleView, "Mau makan apa hari ini?", "apa");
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
        setClick(R.id.tvLihatSemua, MenuSemuaActivity.class);
        setClick(R.id.cartButton, CheckoutActivity.class);
    }

    private void setupSearch() {
        MenuSearchHelper.bindSubmitToMenuSemua(this, R.id.etSearchHome);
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
    }
}


