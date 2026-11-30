package com.example.myapplication;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String fullReport = GameStatsManager.buildStatsReport(this);
        String globalSection = extractGlobalSection(fullReport);
        String duelSection   = extractDuelSection(fullReport);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#0A0015"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        root.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText("📊 Statistiques");
        title.setTextColor(Color.parseColor("#AFA9EC"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 12);

        TextView subtitle = new TextView(this);
        subtitle.setText("Hall of Fame galactique");
        subtitle.setTextColor(Color.parseColor("#4ECDC4"));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 28);

        LinearLayout summaryCard = createCard();
        summaryCard.addView(createCardTitle("✨ Aperçu"));
        summaryCard.addView(createCardText(buildQuickSummary(globalSection, duelSection)));

        LinearLayout btnPlayers = createActionCard("👤", "Voir les joueurs",
            "Profils, victoires et défaites", R.drawable.card_action_players);
        LinearLayout btnDuels   = createActionCard("⚔️", "Voir face-à-face",
            "Rivalités et historiques", R.drawable.card_action_duels);
        LinearLayout btnReset   = createActionCard("🗑", "Réinitialiser les stats",
            "Effacer toutes les données", R.drawable.card_action_reset);

        LinearLayout infoCard = createCard();
        infoCard.addView(createCardTitle("🚀 Navigation"));
        infoCard.addView(createCardText(
            "• Joueurs : victoires, défaites, égalités\n" +
            "• Face-à-face : rivalités entre joueurs\n" +
            "• Reset : vide toutes les stats"));

        root.addView(title);
        root.addView(subtitle);
        root.addView(summaryCard);
        root.addView(space(20));
        root.addView(btnPlayers);
        root.addView(space(14));
        root.addView(btnDuels);
        root.addView(space(14));
        root.addView(btnReset);
        root.addView(space(20));
        root.addView(infoCard);

        scrollView.addView(root);
        setContentView(scrollView);

        btnPlayers.setOnClickListener(v -> showStyledDialog(
            "👤 Statistiques des joueurs",
            globalSection.isEmpty() ? "Aucune statistique joueur." : globalSection));

        btnDuels.setOnClickListener(v -> showStyledDialog(
            "⚔️ Face-à-face",
            duelSection.isEmpty() ? "Aucun duel enregistré." : duelSection));

        btnReset.setOnClickListener(v -> showResetDialog());
    }

    private void showResetDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(36, 36, 36, 28);
        container.setBackground(ContextCompat.getDrawable(this, R.drawable.dialog_background));

        TextView tvTitle = new TextView(this);
        tvTitle.setText("🗑 Réinitialiser ?");
        tvTitle.setTextColor(Color.parseColor("#FF8FB1"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 18);

        TextView tvMessage = new TextView(this);
        tvMessage.setText("Tu veux vraiment supprimer toutes les statistiques ?");
        tvMessage.setTextColor(Color.WHITE);
        tvMessage.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setLineSpacing(10f, 1.1f);
        tvMessage.setPadding(0, 0, 0, 24);

        LinearLayout buttonsRow = new LinearLayout(this);
        buttonsRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonsRow.setGravity(Gravity.CENTER);

        Button btnCancel = new Button(this);
        btnCancel.setText("Annuler");
        btnCancel.setAllCaps(false);
        btnCancel.setTextColor(Color.WHITE);
        btnCancel.setBackground(ContextCompat.getDrawable(this, R.drawable.card_action_players));
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cancelParams.setMarginEnd(12);
        btnCancel.setLayoutParams(cancelParams);

        Button btnConfirm = new Button(this);
        btnConfirm.setText("Oui");
        btnConfirm.setAllCaps(false);
        btnConfirm.setTextColor(Color.WHITE);
        btnConfirm.setBackground(ContextCompat.getDrawable(this, R.drawable.card_action_reset));
        btnConfirm.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        buttonsRow.addView(btnCancel);
        buttonsRow.addView(btnConfirm);
        container.addView(tvTitle);
        container.addView(tvMessage);
        container.addView(buttonsRow);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(container).create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            GameStatsManager.clearAll(this);
            dialog.dismiss();
            recreate();
        });
        dialog.show();
    }

    private String extractGlobalSection(String report) {
        String marker = "FACE-À-FACE";
        int index = report.indexOf(marker);
        return index == -1 ? report.trim() : report.substring(0, index).trim();
    }

    private String extractDuelSection(String report) {
        String marker = "FACE-À-FACE";
        int index = report.indexOf(marker);
        if (index == -1) return "";
        return report.substring(index).trim()
            .replace("⚔️", "").replace("⚔", "").replace("FACE-À-FACE", "").trim();
    }

    private LinearLayout createActionCard(String icon, String title, String subtitle, int backgroundRes) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(ContextCompat.getDrawable(this, backgroundRes));
        card.setPadding(28, 24, 28, 24);
        card.setClickable(true);
        card.setFocusable(true);
        card.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        iconView.setPadding(0, 0, 20, 0);

        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);
        textContainer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(Color.parseColor("#D9D6F8"));
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        subtitleView.setPadding(0, 4, 0, 0);

        TextView arrowView = new TextView(this);
        arrowView.setText("›");
        arrowView.setTextColor(Color.WHITE);
        arrowView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);

        textContainer.addView(titleView);
        textContainer.addView(subtitleView);
        card.addView(iconView);
        card.addView(textContainer);
        card.addView(arrowView);
        return card;
    }

    private String buildQuickSummary(String globalSection, String duelSection) {
        int playersCount = GameStatsManager.getPlayersCount(this);
        String[] blocks = duelSection.split("\n\n");
        int duelCount = 0;
        for (String b : blocks) if (!b.trim().isEmpty()) duelCount++;
        return "Joueurs enregistrés : " + playersCount + "\nDuels enregistrés : " + duelCount;
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(ContextCompat.getDrawable(this, R.drawable.card_stats_bg));
        card.setPadding(28, 28, 28, 28);
        card.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private TextView createCardTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        tv.setPadding(0, 0, 0, 12);
        return tv;
    }

    private TextView createCardText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#D6D6F5"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tv.setLineSpacing(10f, 1.1f);
        return tv;
    }

    private void showStyledDialog(String title, String content) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(36, 36, 36, 28);
        container.setBackground(ContextCompat.getDrawable(this, R.drawable.dialog_background));

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(Color.parseColor("#AFA9EC"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 20);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        TextView tvContent = new TextView(this);
        tvContent.setText(content);
        tvContent.setTextColor(Color.WHITE);
        tvContent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tvContent.setLineSpacing(10f, 1.1f);
        tvContent.setPadding(0, 0, 0, 20);

        Button btnClose = new Button(this);
        btnClose.setText("Fermer");
        btnClose.setAllCaps(false);
        btnClose.setTextColor(Color.WHITE);
        btnClose.setBackground(ContextCompat.getDrawable(this, R.drawable.card_action_duels));

        scroll.addView(tvContent);
        container.addView(tvTitle);
        container.addView(scroll);
        container.addView(btnClose);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(container).create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private TextView space(int height) {
        TextView tv = new TextView(this);
        tv.setHeight(height);
        return tv;
    }
}
