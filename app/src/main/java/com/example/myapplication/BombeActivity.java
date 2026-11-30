package com.example.myapplication;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BombeActivity extends AppCompatActivity {

    private final String[][] plateau = new String[3][3];
    private String joueurActuel = "❌";
    private boolean partieTerminee = false;
    private boolean enAttente = false;
    private int scoreX = 0, scoreO = 0, manches = 0;
    private String playerXName = "Joueur X";
    private String playerOName = "Joueur O";

    // bombes stored as encoded strings "i,j"
    private final Set<String> bombes = new HashSet<>();

    private TextView tvTourBombe, tvBScoreX, tvBScoreO, tvBManches;
    private Button[][] boutons = new Button[3][3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bombe);

        playerXName = getIntent().getStringExtra("PLAYER_X") != null
            ? getIntent().getStringExtra("PLAYER_X") : "Joueur X";
        playerOName = getIntent().getStringExtra("PLAYER_O") != null
            ? getIntent().getStringExtra("PLAYER_O") : "Joueur O";

        tvTourBombe = findViewById(R.id.tvTourBombe);
        tvBScoreX   = findViewById(R.id.tvBScoreX);
        tvBScoreO   = findViewById(R.id.tvBScoreO);
        tvBManches  = findViewById(R.id.tvBManches);

        int[][] ids = {
            {R.id.bbtn00, R.id.bbtn01, R.id.bbtn02},
            {R.id.bbtn10, R.id.bbtn11, R.id.bbtn12},
            {R.id.bbtn20, R.id.bbtn21, R.id.bbtn22}
        };

        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            boutons[i][j] = findViewById(ids[i][j]);
            final int fi = i, fj = j;
            boutons[i][j].setOnClickListener(v -> jouer(fi, fj));
        }

        ((Button) findViewById(R.id.btnBRejouer)).setOnClickListener(v -> reinitialiser());
        placerBombes();
        updateTourText(null);
    }

    private String currentPlayerName() {
        return joueurActuel.equals("❌") ? playerXName : playerOName;
    }

    private void updateTourText(String custom) {
        if (custom != null) {
            tvTourBombe.setText(custom);
        } else {
            tvTourBombe.setText("Tour de " + currentPlayerName() + " 🚀");
        }
    }

    private void saveResult(String winner) {
        GameStatsManager.recordMatch(this, "bombe", playerXName, playerOName, winner);
    }

    private void showGameSnackbar(String message) {
        Snackbar snackbar = Snackbar.make(
            findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT);
        android.view.View view = snackbar.getView();
        view.setBackgroundResource(R.drawable.snackbar_bg);
        view.setPadding(24, 16, 24, 16);
        TextView textView = view.findViewById(com.google.android.material.R.id.snackbar_text);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(16f);
        snackbar.show();
    }

    private void placerBombes() {
        bombes.clear();
        List<String> casesLibres = new ArrayList<>();
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            if (plateau[i][j] == null && boutons[i][j].isEnabled()) {
                casesLibres.add(i + "," + j);
            }
        }
        Collections.shuffle(casesLibres);
        int nb = casesLibres.size() >= 4 ? 2 : (casesLibres.size() >= 2 ? 1 : 0);
        for (int k = 0; k < nb; k++) bombes.add(casesLibres.get(k));
    }

    private void animerExplosion(Button btn) {
        ObjectAnimator scaleX   = ObjectAnimator.ofFloat(btn, "scaleX",    1f, 1.6f, 0.8f, 1.1f, 1f);
        ObjectAnimator scaleY   = ObjectAnimator.ofFloat(btn, "scaleY",    1f, 1.6f, 0.8f, 1.1f, 1f);
        ObjectAnimator rotation = ObjectAnimator.ofFloat(btn, "rotation",  0f, -20f, 20f, -10f, 0f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY, rotation);
        set.setDuration(600);
        set.setInterpolator(new OvershootInterpolator());
        set.start();
    }

    private void animerVictoire(Button btn) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(btn, "scaleX", 1f, 1.3f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(btn, "scaleY", 1f, 1.3f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(400);
        set.start();
    }

    private void jouer(int i, int j) {
        if (partieTerminee || enAttente || plateau[i][j] != null) return;

        String key = i + "," + j;

        if (bombes.contains(key)) {
            enAttente = true;
            animerExplosion(boutons[i][j]);
            boutons[i][j].setText("💥");
            boutons[i][j].setBackgroundColor(0xFF8B0000);
            updateTourText("💣 BOOM ! " + currentPlayerName() + " perd son tour !");
            showGameSnackbar("\uD83D\uDCA5 BOOM ! Tour passé !");

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                plateau[i][j] = null;
                boutons[i][j].setText("");
                boutons[i][j].setBackgroundColor(0xFF1a0a30);
                boutons[i][j].setEnabled(true);
                bombes.remove(key);
                joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";
                updateTourText(null);
                placerBombes();
                enAttente = false;
            }, 1200);
            return;
        }

        plateau[i][j] = joueurActuel;
        boutons[i][j].setText(joueurActuel);
        boutons[i][j].setEnabled(false);
        animerVictoire(boutons[i][j]);
        boutons[i][j].setBackgroundColor(joueurActuel.equals("❌") ? 0xFF2a0a30 : 0xFF0a2a2a);

        if (verifierGagnant()) {
            manches++;
            if (joueurActuel.equals("❌")) scoreX++; else scoreO++;
            tvBScoreX.setText(String.valueOf(scoreX));
            tvBScoreO.setText(String.valueOf(scoreO));
            tvBManches.setText(String.valueOf(manches));
            saveResult(joueurActuel.equals("❌") ? "X" : "O");
            showGameSnackbar("\uD83C\uDF89 " + currentPlayerName() + " a gagné !");
            updateTourText("🏆 " + currentPlayerName() + " a gagné !");
            partieTerminee = true;
            return;
        }

        if (plateauPlein()) {
            manches++;
            tvBManches.setText(String.valueOf(manches));
            saveResult(null);
            showGameSnackbar("😅 Match nul !");
            updateTourText("😅 Match nul !");
            partieTerminee = true;
            return;
        }

        joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";
        updateTourText(null);
        placerBombes();
    }

    private boolean verifierGagnant() {
        for (int i = 0; i < 3; i++) {
            if (plateau[i][0] != null && plateau[i][0].equals(plateau[i][1]) && plateau[i][1].equals(plateau[i][2])) return true;
            if (plateau[0][i] != null && plateau[0][i].equals(plateau[1][i]) && plateau[1][i].equals(plateau[2][i])) return true;
        }
        if (plateau[0][0] != null && plateau[0][0].equals(plateau[1][1]) && plateau[1][1].equals(plateau[2][2])) return true;
        if (plateau[0][2] != null && plateau[0][2].equals(plateau[1][1]) && plateau[1][1].equals(plateau[2][0])) return true;
        return false;
    }

    private boolean plateauPlein() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
            if (plateau[i][j] == null) return false;
        return true;
    }

    private void reinitialiser() {
        bombes.clear();
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            plateau[i][j] = null;
            boutons[i][j].setText("");
            boutons[i][j].setBackgroundColor(0xFF1a0a30);
            boutons[i][j].setEnabled(true);
        }
        joueurActuel = "❌";
        partieTerminee = false;
        enAttente = false;
        updateTourText(null);
        placerBombes();
    }
}
