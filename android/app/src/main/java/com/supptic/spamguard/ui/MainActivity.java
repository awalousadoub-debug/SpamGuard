package com.supptic.spamguard.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueStore;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.viewmodel.SpamViewModel;
import com.supptic.spamguard.viewmodel.UiState;

public final class MainActivity extends AppCompatActivity {
    private static final String STATE_PENDING_TEXT = "pending_analysis_text";
    private static final String STATE_ANALYSIS_RECORDED = "analysis_recorded";

    private TextInputEditText messageInput;
    private MaterialButton analyzeButton;
    private ProgressBar analysisProgress;
    private TextView analysisResult;
    private String pendingAnalysisText = "";
    private boolean analysisRecorded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            pendingAnalysisText = savedInstanceState.getString(STATE_PENDING_TEXT, "");
            analysisRecorded = savedInstanceState.getBoolean(STATE_ANALYSIS_RECORDED);
        }

        messageInput = findViewById(R.id.message_input);
        analyzeButton = findViewById(R.id.analyze_button);
        analysisProgress = findViewById(R.id.analysis_progress);
        analysisResult = findViewById(R.id.analysis_result);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            }
            return false;
        });

        SpamViewModel viewModel = new ViewModelProvider(this).get(SpamViewModel.class);
        analyzeButton.setOnClickListener(view -> {
            String text = messageInput.getText() == null
                    ? ""
                    : messageInput.getText().toString();
            pendingAnalysisText = text.trim();
            analysisRecorded = false;
            viewModel.analyze(text);
        });
        viewModel.getAnalysisState().observe(this, this::renderAnalysisState);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_PENDING_TEXT, pendingAnalysisText);
        outState.putBoolean(STATE_ANALYSIS_RECORDED, analysisRecorded);
        super.onSaveInstanceState(outState);
    }

    private void renderAnalysisState(UiState<AnalysisResponse> state) {
        boolean loading = state.getStatus() == UiState.Status.LOADING;
        analysisProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        analyzeButton.setEnabled(!loading);
        analysisResult.setVisibility(View.VISIBLE);

        if (loading) {
            analysisResult.setText(R.string.analysis_loading);
        } else if (state.getStatus() == UiState.Status.ERROR) {
            analysisResult.setText(getString(R.string.analysis_error, state.getMessage()));
        } else {
            AnalysisResponse response = state.getData();
            if (!analysisRecorded) {
                HistoriqueStore.ajouter(
                        getApplicationContext(),
                        pendingAnalysisText,
                        response.isSpam(),
                        response.getProbabiliteSpam()
                );
                analysisRecorded = true;
            }

            int verdict = response.isSpam() ? R.string.result_spam : R.string.result_ham;
            String probability = getString(
                    R.string.result_probability,
                    response.getProbabiliteSpam() * 100.0
            );
            analysisResult.setText(getString(verdict) + "\n" + probability);
        }
    }
}
