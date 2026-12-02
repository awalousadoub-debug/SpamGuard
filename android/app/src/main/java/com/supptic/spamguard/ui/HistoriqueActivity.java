package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueAnalyse;
import com.supptic.spamguard.data.HistoriqueStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HistoriqueActivity extends AppCompatActivity {
    private HistoriqueAdapter adapter;
    private RecyclerView historyList;
    private TextView emptyHistory;
    private MaterialButton clearHistoryButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        MaterialToolbar toolbar = findViewById(R.id.historyToolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(view -> finish());

        historyList = findViewById(R.id.historyList);
        emptyHistory = findViewById(R.id.emptyHistory);
        clearHistoryButton = findViewById(R.id.clearHistoryButton);
        historyList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoriqueAdapter(this, Collections.emptyList());
        historyList.setAdapter(adapter);
        clearHistoryButton.setOnClickListener(view -> confirmerEffacement());

        actualiserHistorique();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserHistorique();
    }

    private void actualiserHistorique() {
        List<HistoriqueAnalyse> analyses = new ArrayList<>(HistoriqueStore.charger(this));
        Collections.reverse(analyses);
        adapter = new HistoriqueAdapter(this, analyses);
        historyList.setAdapter(adapter);

        boolean vide = analyses.isEmpty();
        emptyHistory.setVisibility(vide ? View.VISIBLE : View.GONE);
        historyList.setVisibility(vide ? View.GONE : View.VISIBLE);
        clearHistoryButton.setEnabled(!vide);
    }

    private void confirmerEffacement() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.clear_history_confirmation)
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.clear, (dialog, which) -> {
                    HistoriqueStore.effacer(this);
                    actualiserHistorique();
                })
                .show();
    }
}
