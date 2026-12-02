package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.viewmodel.SpamViewModel;
import com.supptic.spamguard.viewmodel.UiState;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public final class MainActivity extends AppCompatActivity {
    private TextInputEditText messageInput;
    private Button analyzeButton;
    private ProgressBar analysisProgress;
    private TextView analysisResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        messageInput = findViewById(R.id.message_input);
        analyzeButton = findViewById(R.id.analyze_button);
        analysisProgress = findViewById(R.id.analysis_progress);
        analysisResult = findViewById(R.id.analysis_result);

        SpamViewModel viewModel = new ViewModelProvider(this).get(SpamViewModel.class);
        analyzeButton.setOnClickListener(view -> {
            String text = messageInput.getText() == null ? "" : messageInput.getText().toString();
            viewModel.analyze(text);
        });
        viewModel.getAnalysisState().observe(this, this::renderAnalysisState);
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
            int verdict = response.isSpam() ? R.string.result_spam : R.string.result_ham;
            String probability = getString(
                    R.string.result_probability,
                    response.getProbabiliteSpam() * 100.0
            );
            analysisResult.setText(getString(verdict) + "\n" + probability);
        }
    }
}
