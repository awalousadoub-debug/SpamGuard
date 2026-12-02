package com.supptic.spamguard.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.supptic.spamguard.R;

public final class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton historyButton = findViewById(R.id.openHistoryButton);
        historyButton.setOnClickListener(
                view -> startActivity(new Intent(this, HistoriqueActivity.class))
        );
    }
}
