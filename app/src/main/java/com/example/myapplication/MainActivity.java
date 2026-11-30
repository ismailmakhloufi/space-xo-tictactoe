package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView btnHelp = findViewById(R.id.btnHelp);
        btnHelp.setOnClickListener(v -> showHelpDialog());

        SharedPreferences prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        boolean firstLaunch = prefs.getBoolean("first_launch", true);
        if (firstLaunch) {
            showHelpDialog();
            prefs.edit().putBoolean("first_launch", false).apply();
        }

        findViewById(R.id.btnVsRobot).setOnClickListener(v -> {
            Intent intent = new Intent(this, DifficulteActivity.class);
            intent.putExtra("PLAYER_X", "Toi");
            intent.putExtra("PLAYER_O", "Robot");
            startActivity(intent);
        });

        ((LinearLayout) findViewById(R.id.btnVsAmi)).setOnClickListener(v ->
            showPlayersDialog("Démarrer vs Ami", (playerX, playerO) -> {
                Intent intent = new Intent(this, GameActivity.class);
                intent.putExtra("robot", false);
                intent.putExtra("PLAYER_X", playerX);
                intent.putExtra("PLAYER_O", playerO);
                startActivity(intent);
            })
        );

        ((LinearLayout) findViewById(R.id.btnBombe)).setOnClickListener(v ->
            showPlayersDialog("💣 Démarrer Mode Bombe", (playerX, playerO) -> {
                Intent intent = new Intent(this, BombeActivity.class);
                intent.putExtra("PLAYER_X", playerX);
                intent.putExtra("PLAYER_O", playerO);
                startActivity(intent);
            })
        );

        ((LinearLayout) findViewById(R.id.btnQuiz)).setOnClickListener(v ->
            showPlayersDialog("🌌 Démarrer Mode Quiz", (playerX, playerO) -> {
                Intent intent = new Intent(this, SelectionQuizActivity.class);
                intent.putExtra("PLAYER_X", playerX);
                intent.putExtra("PLAYER_O", playerO);
                startActivity(intent);
            })
        );

        ((LinearLayout) findViewById(R.id.btnGeoBingo)).setOnClickListener(v ->
            showPlayersDialog("Démarrer Geo Bingo", (playerX, playerO) -> {
                Intent intent = new Intent(this, GeoBingoActivity.class);
                intent.putExtra("PLAYER_X", playerX);
                intent.putExtra("PLAYER_O", playerO);
                startActivity(intent);
            })
        );

        int statsId = getResources().getIdentifier("btnStats", "id", getPackageName());
        if (statsId != 0) {
            LinearLayout btnStats = findViewById(statsId);
            if (btnStats != null) {
                btnStats.setOnClickListener(v -> startActivity(new Intent(this, StatsActivity.class)));
            }
        }
    }

    private void showHelpDialog() {
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_help, null);
        TextView tvHelpContent = view.findViewById(R.id.tvHelpContent);
        Button btnCloseHelp = view.findViewById(R.id.btnCloseHelp);

        tvHelpContent.setText(
            "❌/⭕ Concept Général du jeu\n" +
            "• À tour de rôle, chaque joueur place son\n" +
            "symbole dans une case vide. Une partie se termine lorsqu'un joueur aligne trois\n" +
            "symboles identiques sur une ligne, une colonne ou une diagonale, ou lorsque toutes\n" +
            "les cases sont remplies sans qu'aucun joueur n'ait gagné, ce qui entraîne une partie\n" +
            "nulle.\n\n" +
            "🌍 Geo Bingo\n" +
            "• Clique sur une case\n" +
            "• Donne une réponse correcte selon les images\n" +
            "• Si la réponse est fausse, tu perds ton tour\n\n" +
            "🌌 Quiz\n" +
            "• Clique sur une case pour recevoir une question\n" +
            "• Tu as 15 secondes pour répondre\n" +
            "• Bonne réponse = tu joues\n" +
            "• Mauvaise réponse ou temps écoulé = tour perdu\n\n" +
            "💣 Mode Bombe\n" +
            "• Certaines cases sont piégées\n" +
            "• Si tu tombes sur une bombe, ton tour passe\n\n" +
            "📊 Statistiques\n" +
            "• Les parties entre joueurs sont enregistrées\n" +
            "• Tu peux voir les victoires, défaites et face-à-face"
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(view)
            .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCloseHelp.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    interface OnPlayersConfirmed {
        void onConfirmed(String playerX, String playerO);
    }

    private void showPlayersDialog(String title, OnPlayersConfirmed callback) {
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_players, null);
        TextView tvTitle = view.findViewById(R.id.tvDialogPlayersTitle);
        TextView tvSubtitle = view.findViewById(R.id.tvDialogPlayersSubtitle);
        EditText etPlayerX = view.findViewById(R.id.etPlayerX);
        EditText etPlayerO = view.findViewById(R.id.etPlayerO);
        Button btnStart = view.findViewById(R.id.btnStartGame);
        Button btnCancel = view.findViewById(R.id.btnCancelPlayers);

        tvTitle.setText(title);
        tvSubtitle.setText("Entre les noms des deux joueurs");

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(view)
            .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnStart.setOnClickListener(v -> {
            String playerX = etPlayerX.getText().toString().trim();
            String playerO = etPlayerO.getText().toString().trim();

            if (playerX.isEmpty()) {
                etPlayerX.setError("Nom requis");
                return;
            }
            if (playerO.isEmpty()) {
                etPlayerO.setError("Nom requis");
                return;
            }
            if (playerX.equalsIgnoreCase(playerO)) {
                etPlayerO.setError("Choisis un nom différent");
                return;
            }

            dialog.dismiss();
            callback.onConfirmed(playerX, playerO);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
