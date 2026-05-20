package com.example.dcelup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class TambahMetodePembayaranActivity extends AppCompatActivity {
    private View dotGopay;
    private View dotOvo;
    private View dotDana;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tambahmetodepembayaranpage);
        setupClicks();
    }

    private void setupClicks() {
        View back = findViewById(R.id.btnBackTambahMetode);
        if (back != null) back.setOnClickListener(v -> finish());

        setClick(R.id.btnKembaliMetode, MetodePembayaranActivity.class);
        setClick(R.id.btnSimpanMetode, MetodePembayaranActivity.class);
        setClick(R.id.navHomeTab, HomeActivity.class);
        setClick(R.id.navMenuTab, MenuSemuaActivity.class);
        setClick(R.id.navPesananTab, PesananActivity.class);
        setClick(R.id.navProfilTab, ProfilActivity.class);

        dotGopay = findViewById(R.id.dotWalletGopay);
        dotOvo = findViewById(R.id.dotWalletOvo);
        dotDana = findViewById(R.id.dotWalletDana);

        View rowGopay = findViewById(R.id.rowWalletGopay);
        View rowOvo = findViewById(R.id.rowWalletOvo);
        View rowDana = findViewById(R.id.rowWalletDana);

        if (rowGopay != null) rowGopay.setOnClickListener(v -> selectWallet(dotGopay));
        if (rowOvo != null) rowOvo.setOnClickListener(v -> selectWallet(dotOvo));
        if (rowDana != null) rowDana.setOnClickListener(v -> selectWallet(dotDana));
    }

    private void selectWallet(View selected) {
        if (dotGopay != null) {
            dotGopay.setBackgroundResource(selected == dotGopay ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
        }
        if (dotOvo != null) {
            dotOvo.setBackgroundResource(selected == dotOvo ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
        }
        if (dotDana != null) {
            dotDana.setBackgroundResource(selected == dotDana ? R.drawable.bg_radio_selected_red : R.drawable.bg_radio_unselected_gray);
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
}
