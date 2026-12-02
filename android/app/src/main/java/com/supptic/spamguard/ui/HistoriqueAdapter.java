package com.supptic.spamguard.ui;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueAnalyse;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class HistoriqueAdapter
        extends RecyclerView.Adapter<HistoriqueAdapter.AnalyseViewHolder> {
    private final List<HistoriqueAnalyse> analyses;
    private final Context context;

    public HistoriqueAdapter(Context context, List<HistoriqueAnalyse> analyses) {
        this.context = context;
        this.analyses = new ArrayList<>(analyses);
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        MaterialCardView card = new MaterialCardView(context);
        card.setUseCompatPadding(true);
        card.setRadius(dp(12));
        card.setCardElevation(dp(2));
        card.setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.addView(content);

        TextView message = new TextView(context);
        message.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
        content.addView(message);

        TextView verdict = new TextView(context);
        verdict.setPadding(0, dp(8), 0, 0);
        verdict.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        content.addView(verdict);

        TextView date = new TextView(context);
        date.setPadding(0, dp(4), 0, 0);
        date.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        content.addView(date);

        return new AnalyseViewHolder(card, message, verdict, date);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        HistoriqueAnalyse analyse = analyses.get(position);
        holder.message.setText(analyse.getTexte());
        holder.verdict.setText(context.getString(
                analyse.isSpam() ? R.string.spam_result : R.string.ham_result
        ));
        holder.verdict.setTextColor(ContextCompat.getColor(
                context,
                analyse.isSpam() ? R.color.spam : R.color.ham
        ));
        holder.date.setText(context.getString(
                R.string.spam_probability,
                analyse.getProbabiliteSpam() * 100
        ));
        CharSequence date = DateFormat.getMediumDateFormat(context)
                .format(new Date(analyse.getDateEpochMillis()));
        CharSequence heure = DateFormat.getTimeFormat(context)
                .format(new Date(analyse.getDateEpochMillis()));
        holder.date.append(" · " + date + " " + heure);
    }

    @Override
    public int getItemCount() {
        return analyses.size();
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static final class AnalyseViewHolder extends RecyclerView.ViewHolder {
        private final TextView message;
        private final TextView verdict;
        private final TextView date;

        AnalyseViewHolder(
                @NonNull View itemView,
                TextView message,
                TextView verdict,
                TextView date
        ) {
            super(itemView);
            this.message = message;
            this.verdict = verdict;
            this.date = date;
        }
    }
}
