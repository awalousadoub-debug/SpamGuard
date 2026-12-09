package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueStore;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.HealthResponse;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.viewmodel.SpamViewModel;
import com.supptic.spamguard.viewmodel.UiState;

public final class MainActivity extends AppCompatActivity {
    private static final String STATE_PENDING_TEXT = "pending_analysis_text";
    private static final String STATE_ANALYSIS_RECORDED = "analysis_recorded";

    private SpamViewModel viewModel;
    private TextInputEditText messageInput;
    private MaterialButton analyzeButton;
    private LinearProgressIndicator analysisProgress;
    private TextInputLayout messageLayout;
    private MaterialCardView cardResult;
    private Chip serverStatusChip;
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

        messageLayout = findViewById(R.id.tilMessage);
        messageInput = findViewById(R.id.message_input);
        analyzeButton = findViewById(R.id.analyze_button);
        analysisProgress = findViewById(R.id.analysis_progress);
        cardResult = findViewById(R.id.cardResultat);
        serverStatusChip = findViewById(R.id.chipServeur);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_historique) {
                openHistory();
                return true;
            } else if (itemId == R.id.action_server_config) {
                showServerConfigDialog();
                return true;
            }
            return false;
        });
        findViewById(R.id.openHistoryButton).setOnClickListener(view -> openHistory());

        findViewById(R.id.btnColler).setOnClickListener(view -> pasteFromClipboard());
        findViewById(R.id.chipArnaque).setOnClickListener(view ->
                messageInput.setText(R.string.texte_exemple_arnaque));
        findViewById(R.id.chipNormal).setOnClickListener(view ->
                messageInput.setText(R.string.texte_exemple_normal));

        viewModel = new ViewModelProvider(this).get(SpamViewModel.class);
        serverStatusChip.setOnClickListener(view -> viewModel.loadHealth());
        analyzeButton.setOnClickListener(view -> {
            String text = messageInput.getText() == null
                    ? ""
                    : messageInput.getText().toString();
            if (text.trim().isEmpty()) {
                messageLayout.setError(getString(R.string.erreur_vide));
                return;
            }
            messageLayout.setError(null);
            pendingAnalysisText = text.trim();
            analysisRecorded = false;
            hideKeyboard();
            viewModel.analyze(text);
        });
        viewModel.getAnalysisState().observe(this, this::renderAnalysisState);
        viewModel.getHealthState().observe(this, this::renderServerStatus);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadHealth();
        }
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

        if (loading) {
            return;
        } else if (state.getStatus() == UiState.Status.ERROR) {
            Snackbar.make(findViewById(R.id.racine), state.getMessage(), Snackbar.LENGTH_LONG)
                    .setAction(R.string.reessayer, view -> viewModelAnalyze())
                    .show();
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
            showResult(response);
        }
    }

    private void renderServerStatus(UiState<HealthResponse> state) {
        if (state.getStatus() == UiState.Status.LOADING) {
            serverStatusChip.setText(R.string.server_checking);
            serverStatusChip.setChipBackgroundColor(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.on_primary_20)));
            return;
        }

        boolean online = state.getStatus() == UiState.Status.SUCCESS
                && state.getData() != null
                && "ok".equals(state.getData().getStatut());
        serverStatusChip.setText(online ? R.string.server_online : R.string.server_offline);
        serverStatusChip.setChipBackgroundColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, online ? R.color.safe : R.color.danger)));
    }

    private void viewModelAnalyze() {
        String text = messageInput.getText() == null ? "" : messageInput.getText().toString();
        if (text.trim().isEmpty()) {
            messageLayout.setError(getString(R.string.erreur_vide));
            return;
        }
        pendingAnalysisText = text.trim();
        analysisRecorded = false;
        viewModel.analyze(text);
    }

    private void showResult(AnalysisResponse response) {
        boolean spam = response.isSpam();
        int color = ContextCompat.getColor(this, spam ? R.color.danger : R.color.safe);
        int container = ContextCompat.getColor(this, spam ? R.color.danger_container : R.color.safe_container);

        cardResult.setCardBackgroundColor(container);
        cardResult.setStrokeColor(color);

        ImageView verdictIcon = findViewById(R.id.ivVerdict);
        verdictIcon.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
        verdictIcon.setBackgroundTintList(ColorStateList.valueOf(color));
        ImageViewCompat.setImageTintList(verdictIcon,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.on_primary)));

        TextView verdict = findViewById(R.id.tvVerdict);
        verdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
        verdict.setTextColor(color);
        ((TextView) findViewById(R.id.tvConfiance))
                .setText(getString(R.string.confiance_format, response.getConfiance()));
        ((TextView) findViewById(R.id.tvConseil))
                .setText(spam ? R.string.conseil_spam : R.string.conseil_fiable);

        LinearProgressIndicator gauge = findViewById(R.id.barreConfiance);
        gauge.setIndicatorColor(color);
        gauge.setProgressCompat(0, false);
        gauge.setProgressCompat(response.getConfiance(), true);

        cardResult.setVisibility(View.VISIBLE);
        cardResult.setAlpha(0f);
        cardResult.setTranslationY(48f);
        cardResult.animate().alpha(1f).translationY(0f).setDuration(350).start();
        NestedScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, cardResult.getTop()));
    }

    private void showServerConfigDialog() {
        String currentUrl = RetrofitClient.getBaseUrl(this);
        final TextInputEditText input = new TextInputEditText(this);
        input.setText(currentUrl);
        input.setHint(R.string.dialog_server_hint);

        TextInputLayout inputLayout = new TextInputLayout(this);
        inputLayout.setPadding(48, 16, 48, 0);
        inputLayout.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_server_title)
                .setView(inputLayout)
                .setNeutralButton(R.string.dialog_server_preset_hosted, (dialog, which) -> {
                    String url = RetrofitClient.DEFAULT_BASE_URL;
                    RetrofitClient.setBaseUrl(this, url);
                    viewModel.loadHealth();
                    Snackbar.make(findViewById(R.id.racine),
                            getString(R.string.dialog_server_updated, url),
                            Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String newUrl = input.getText() != null ? input.getText().toString() : "";
                    String formatted = RetrofitClient.formatUrl(newUrl);
                    RetrofitClient.setBaseUrl(this, formatted);
                    viewModel.loadHealth();
                    Snackbar.make(findViewById(R.id.racine),
                            getString(R.string.dialog_server_updated, formatted),
                            Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private void pasteFromClipboard() {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        if (clipboard != null && clipboard.hasPrimaryClip()
                && clipboard.getPrimaryClip() != null
                && clipboard.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
            messageInput.setText(item.coerceToText(this));
        } else {
            Snackbar.make(findViewById(R.id.racine), R.string.presse_papiers_vide,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    private void openHistory() {
        startActivity(new Intent(this, HistoriqueActivity.class));
    }
}
