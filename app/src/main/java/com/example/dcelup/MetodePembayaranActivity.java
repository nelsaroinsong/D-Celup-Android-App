package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class MetodePembayaranActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.metodepembayaranpage);
        setupClicks();
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackMetode);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }

        setClick(R.id.btnTambahMetode, TambahMetodePembayaranActivity.class);
        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);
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
}
