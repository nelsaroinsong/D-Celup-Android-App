package com.example.dcelup;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class ChatOutletActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_outlet);

        View back = findViewById(R.id.btnBackChatOutlet);
        if (back != null) {
            back.setOnClickListener(v -> finish());
        }
    }
}
