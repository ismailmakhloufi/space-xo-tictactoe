package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private final String[][] plateau = new String[3][3];
    private String joueurActuel = "❌";
    private boolean partieTerminee = false;
    private int scoreX = 0, scoreO = 0, manches = 0;
    private boolean modeRobot = false;
    private String difficulte = "difficile";
    private String playerXName = "Joueur X";
    private String playerOName = "Joueur O";

    private TextView tvTour, tvScoreX, tvScoreO, tvManches;
    private Button[][] boutons = new Button[3][3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        modeRobot = getIntent().getBooleanExtra("robot", false);
        difficulte = getIntent().getStringExtra("difficulte") != null
            ? getIntent().getStringExtra("difficulte") : "difficile";
        playerXName = getIntent().getStringExtra("PLAYER_X") != null
            ? getIntent().getStringExtra("PLAYER_X") : (modeRobot ? "Toi" : "Joueur X");
        playerOName = getIntent().getStringExtra("PLAYER_O") != null
            ? getIntent().getStringExtra("PLAYER_O") : (modeRobot ? "Robot" : "Joueur O");

        tvTour = findViewById(R.id.tvTour);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvManches = findViewById(R.id.tvManches);

        int[][] ids = {
            {R.id.btn00, R.id.btn01, R.id.btn02},
            {R.id.btn10, R.id.btn11, R.id.btn12},
            {R.id.btn20, R.id.btn21, R.id.btn22}
        };

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                boutons[i][j] = findViewById(ids[i][j]);
                final int fi = i, fj = j;
                boutons[i][j].setOnClickListener(v -> jouer(fi, fj));
            }
        }

        ((Button) findViewById(R.id.btnRejouer)).setOnClickListener(v -> reinitialiser());
        updateTourText(null);
    }

    private String getCurrentPlayerName() {
        return joueurActuel.equals("❌") ? playerXName : playerOName;
    }

    private void updateTourText(String customText) {
        if (customText != null) {
            tvTour.setText(customText);
        } else if (modeRobot && joueurActuel.equals("⭕")) {
            tvTour.setText("🤖 " + playerOName + " réfléchit...");
        } else if (joueurActuel.equals("❌")) {
            tvTour.setText("Tour de " + playerXName + " ❌");
        } else {
            tvTour.setText("Tour de " + playerOName + " ⭕");
        }
    }

    private void saveResult(String winner) {
        GameStatsManager.recordMatch(this,
            modeRobot ? "vs_robot" : "classic",
            playerXName, playerOName, winner);
    }

    private void jouer(int i, int j) {
        if (partieTerminee || plateau[i][j] != null) return;
        if (modeRobot && joueurActuel.equals("⭕")) return;

        plateau[i][j] = joueurActuel;
        boutons[i][j].setText(joueurActuel);
        boutons[i][j].setBackgroundColor(
            joueurActuel.equals("❌") ? 0xFF2a0a30 : 0xFF0a2a2a
        );

        if (verifierGagnant()) {
            manches++;
            if (joueurActuel.equals("❌")) scoreX++; else scoreO++;
            tvScoreX.setText(String.valueOf(scoreX));
            tvScoreO.setText(String.valueOf(scoreO));
            tvManches.setText(String.valueOf(manches));
            String msg = "🏆 " + getCurrentPlayerName() + " a gagné !";
            saveResult(joueurActuel.equals("❌") ? "X" : "O");
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            updateTourText(msg);
            partieTerminee = true;
            return;
        }

        if (plateauPlein()) {
            manches++;
            tvManches.setText(String.valueOf(manches));
            saveResult(null);
            Toast.makeText(this, "😅 Match nul !", Toast.LENGTH_LONG).show();
            updateTourText("😅 Match nul !");
            partieTerminee = true;
            return;
        }

        joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";

        if (modeRobot && joueurActuel.equals("⭕")) {
            updateTourText(null);
            desactiverBoutons();
            new Handler(Looper.getMainLooper()).postDelayed(this::jouerRobot, 800);
        } else {
            updateTourText(null);
        }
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

    private void jouerRobot() {
        if (partieTerminee) return;
        int[] coup = trouverMeilleurCoup();
        if (coup != null) {
            plateau[coup[0]][coup[1]] = "⭕";
            boutons[coup[0]][coup[1]].setText("⭕");
            boutons[coup[0]][coup[1]].setBackgroundColor(0xFF0a2a2a);

            if (verifierGagnant()) {
                manches++;
                scoreO++;
                tvScoreO.setText(String.valueOf(scoreO));
                tvManches.setText(String.valueOf(manches));
                saveResult("O");
                Toast.makeText(this, "🤖 " + playerOName + " a gagné !", Toast.LENGTH_LONG).show();
                updateTourText("🤖 " + playerOName + " a gagné !");
                partieTerminee = true;
                return;
            }

            if (plateauPlein()) {
                manches++;
                tvManches.setText(String.valueOf(manches));
                saveResult(null);
                Toast.makeText(this, "😅 Match nul !", Toast.LENGTH_LONG).show();
                updateTourText("😅 Match nul !");
                partieTerminee = true;
                return;
            }
        }

        joueurActuel = "❌";
        updateTourText(null);
        activerBoutons();
    }

    private int[] trouverMeilleurCoup() {
        switch (difficulte) {
            case "facile": return coupAleatoire();
            case "moyen":  return coupMoyen();
            default:       return coupDifficile();
        }
    }

    private int[] coupAleatoire() {
        List<int[]> libres = new ArrayList<>();
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (plateau[i][j] == null) libres.add(new int[]{i, j});
        if (libres.isEmpty()) return null;
        return libres.get(new Random().nextInt(libres.size()));
    }

    private int[] coupMoyen() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            if (plateau[i][j] == null) {
                plateau[i][j] = "❌";
                if (verifierGagnant()) { plateau[i][j] = null; return new int[]{i, j}; }
                plateau[i][j] = null;
            }
        }
        return coupAleatoire();
    }

    private int[] coupDifficile() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            if (plateau[i][j] == null) {
                plateau[i][j] = "⭕";
                if (verifierGagnant()) { plateau[i][j] = null; return new int[]{i, j}; }
                plateau[i][j] = null;
            }
        }
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            if (plateau[i][j] == null) {
                plateau[i][j] = "❌";
                if (verifierGagnant()) { plateau[i][j] = null; return new int[]{i, j}; }
                plateau[i][j] = null;
            }
        }
        if (plateau[1][1] == null) return new int[]{1, 1};
        int[][] coins = {{0,0},{0,2},{2,0},{2,2}};
        List<int[]> libres = new ArrayList<>();
        for (int[] c : coins) if (plateau[c[0]][c[1]] == null) libres.add(c);
        if (!libres.isEmpty()) return libres.get(new Random().nextInt(libres.size()));
        return coupAleatoire();
    }

    private void desactiverBoutons() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
            boutons[i][j].setEnabled(false);
    }

    private void activerBoutons() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
            boutons[i][j].setEnabled(plateau[i][j] == null);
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
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            plateau[i][j] = null;
            boutons[i][j].setText("");
            boutons[i][j].setBackgroundColor(0xFF1a0a30);
            boutons[i][j].setEnabled(true);
        }
        joueurActuel = "❌";
        partieTerminee = false;
        updateTourText(null);
    }
}
