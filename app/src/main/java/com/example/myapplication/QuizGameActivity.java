package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class QuizGameActivity extends AppCompatActivity {

    private final String[][] plateau = new String[3][3];
    private String joueurActuel = "❌";
    private boolean partieTerminee = false;
    private int scoreX = 0, scoreO = 0, manches = 0;
    private boolean questionEnCours = false;
    private int ligneSelectionnee = -1, colonneSelectionnee = -1;
    private String bonneReponse = "";
    private CountDownTimer countDownTimer;
    private long timeLeftMillis = 10000;
    private String playerXName = "Joueur X";
    private String playerOName = "Joueur O";
    private boolean matchRecorded = false;

    private TextView tvQuizTimer, tvJoueurQuiz, tvQuestion, tvQScoreX, tvQScoreO, tvQManches;
    private Button[][] boutons = new Button[3][3];
    private Button[] reponseBoutons = new Button[4];

    private static class Question {
        final String texte;
        final List<String> reponses;
        final String correcte;
        Question(String texte, List<String> reponses, String correcte) {
            this.texte = texte; this.reponses = reponses; this.correcte = correcte;
        }
    }

    private List<Question> questions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_game);

        tvQuizTimer = findViewById(R.id.tvQuizTimer);
        playerXName = getIntent().getStringExtra("PLAYER_X") != null
            ? getIntent().getStringExtra("PLAYER_X") : "Joueur X";
        playerOName = getIntent().getStringExtra("PLAYER_O") != null
            ? getIntent().getStringExtra("PLAYER_O") : "Joueur O";

        tvJoueurQuiz = findViewById(R.id.tvJoueurQuiz);
        tvQuestion   = findViewById(R.id.tvQuestion);
        tvQScoreX    = findViewById(R.id.tvQScoreX);
        tvQScoreO    = findViewById(R.id.tvQScoreO);
        tvQManches   = findViewById(R.id.tvQManches);

        reponseBoutons[0] = findViewById(R.id.btnReponse1);
        reponseBoutons[1] = findViewById(R.id.btnReponse2);
        reponseBoutons[2] = findViewById(R.id.btnReponse3);
        reponseBoutons[3] = findViewById(R.id.btnReponse4);

        int[][] ids = {
            {R.id.qbtn00, R.id.qbtn01, R.id.qbtn02},
            {R.id.qbtn10, R.id.qbtn11, R.id.qbtn12},
            {R.id.qbtn20, R.id.qbtn21, R.id.qbtn22}
        };

        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            boutons[i][j] = findViewById(ids[i][j]);
            final int fi = i, fj = j;
            boutons[i][j].setOnClickListener(v -> {
                if (!partieTerminee && !questionEnCours && plateau[fi][fj] == null) {
                    ligneSelectionnee = fi;
                    colonneSelectionnee = fj;
                    afficherQuestion();
                }
            });
        }

        questions = chargerQuestions();
        if (questions.isEmpty()) {
            showGameSnackbar("❌ Aucune question trouvée !");
            finish();
            return;
        }
        cacherQuiz();
        updateTurnLabel();
    }

    private List<Question> chargerQuestions() {
        List<Question> liste = new ArrayList<>();
        String type = getIntent().getStringExtra("type");
        if (type == null) type = "melange";

        List<String> fichiers = new ArrayList<>();
        switch (type) {
            case "maths":   fichiers.add("math.json"); break;
            case "culture": fichiers.add("culture.json"); break;
            case "tunisie": fichiers.add("tunisie.json"); break;
            default:
                fichiers.add("math.json");
                fichiers.add("culture.json");
                fichiers.add("tunisie.json");
        }

        for (String fichier : fichiers) {
            try {
                String json = new String(getAssets().open(fichier).readAllBytes());
                JSONArray array = new JSONArray(json);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String texte = obj.getString("texte");
                    String correcte = obj.getString("correcte");
                    JSONArray repArray = obj.getJSONArray("reponses");
                    List<String> reponses = new ArrayList<>();
                    for (int j = 0; j < repArray.length(); j++) reponses.add(repArray.getString(j));
                    liste.add(new Question(texte, reponses, correcte));
                }
            } catch (Exception e) {
                Toast.makeText(this, "Erreur fichier : " + fichier, Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
        return liste;
    }

    private void afficherQuestion() {
        questionEnCours = true;
        Question q = questions.get(new Random().nextInt(questions.size()));
        bonneReponse = q.correcte;
        tvQuestion.setText("🌌 " + q.texte);

        List<String> reponsesMelangees = new ArrayList<>(q.reponses);
        Collections.shuffle(reponsesMelangees);
        for (int k = 0; k < 4; k++) {
            final String rep = reponsesMelangees.get(k);
            reponseBoutons[k].setText(rep);
            reponseBoutons[k].setBackgroundColor(0xFF1a0a30);
            reponseBoutons[k].setOnClickListener(v -> verifierReponse(rep));
        }

        afficherVueQuiz();
        startQuestionTimer();
    }

    private void startQuestionTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timeLeftMillis = 10000;
        updateTimerText();

        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                tvQuizTimer.setText("⏳ 0s");
                tvQuizTimer.setTextColor(Color.RED);
                for (Button b : reponseBoutons) b.setEnabled(false);
                questionEnCours = false;
                for (Button btn : reponseBoutons) {
                    if (btn.getText().toString().equals(bonneReponse))
                        btn.setBackgroundColor(0xFF2E7D32);
                }
                showGameSnackbar("⏰ Temps écoulé ! Tour perdu !");
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    cacherQuiz();
                    for (Button b : reponseBoutons) b.setEnabled(true);
                    joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";
                    updateTurnLabel();
                }, 800);
            }
        }.start();
    }

    private void stopQuestionTimer() {
        if (countDownTimer != null) { countDownTimer.cancel(); countDownTimer = null; }
        tvQuizTimer.setText("⏳ 10s");
        tvQuizTimer.setTextColor(Color.WHITE);
    }

    private void updateTimerText() {
        int seconds = (int) (timeLeftMillis / 1000);
        tvQuizTimer.setText("⏳ " + seconds + "s");
        int color;
        if (seconds > 6) color = Color.parseColor("#4CAF50");
        else if (seconds > 3) color = Color.parseColor("#FF9800");
        else color = Color.parseColor("#F44336");
        tvQuizTimer.setTextColor(color);
    }

    private void verifierReponse(String reponse) {
        stopQuestionTimer();
        for (Button b : reponseBoutons) b.setEnabled(false);

        if (reponse.equals(bonneReponse)) {
            for (Button btn : reponseBoutons)
                if (btn.getText().toString().equals(reponse)) btn.setBackgroundColor(0xFF2E7D32);
            showGameSnackbar("✅ Bonne réponse !");
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                cacherQuiz();
                for (Button b : reponseBoutons) b.setEnabled(true);
                questionEnCours = false;
                jouer(ligneSelectionnee, colonneSelectionnee);
            }, 600);
        } else {
            for (Button btn : reponseBoutons) {
                String text = btn.getText().toString();
                if (text.equals(reponse)) btn.setBackgroundColor(0xFFB71C1C);
                else if (text.equals(bonneReponse)) btn.setBackgroundColor(0xFF2E7D32);
            }
            showGameSnackbar("❌ Mauvaise réponse ! Tour passé !");
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                cacherQuiz();
                for (Button b : reponseBoutons) b.setEnabled(true);
                questionEnCours = false;
                joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";
                updateTurnLabel();
            }, 800);
        }
    }

    private void jouer(int i, int j) {
        if (partieTerminee || plateau[i][j] != null) return;

        plateau[i][j] = joueurActuel;
        boutons[i][j].setText(joueurActuel);
        boutons[i][j].setBackgroundColor(joueurActuel.equals("❌") ? 0xFF2a0a30 : 0xFF0a2a2a);

        if (verifierGagnant()) {
            manches++;
            if (joueurActuel.equals("❌")) scoreX++; else scoreO++;
            tvQScoreX.setText(String.valueOf(scoreX));
            tvQScoreO.setText(String.valueOf(scoreO));
            tvQManches.setText(String.valueOf(manches));

            if (!matchRecorded) {
                GameStatsManager.recordMatch(this, "quiz", playerXName, playerOName,
                    joueurActuel.equals("❌") ? "X" : "O");
                matchRecorded = true;
            }

            String winnerName = joueurActuel.equals("❌") ? playerXName : playerOName;
            showGameSnackbar("🏆 " + winnerName + " a gagné !");
            tvJoueurQuiz.setText("🏆 " + winnerName + " a gagné !");
            partieTerminee = true;
            reinitialiserPlateau();
            return;
        }

        if (plateauPlein()) {
            manches++;
            tvQManches.setText(String.valueOf(manches));
            if (!matchRecorded) {
                GameStatsManager.recordMatch(this, "quiz", playerXName, playerOName, null);
                matchRecorded = true;
            }
            showGameSnackbar("😅 Match nul !");
            tvJoueurQuiz.setText("😅 Match nul !");
            partieTerminee = true;
            reinitialiserPlateau();
            return;
        }

        joueurActuel = joueurActuel.equals("❌") ? "⭕" : "❌";
        updateTurnLabel();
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

    private void reinitialiserPlateau() {
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) {
            plateau[i][j] = null;
            boutons[i][j].setText("");
            boutons[i][j].setBackgroundColor(0xFF1a0a30);
        }
        partieTerminee = false;
        joueurActuel = "❌";
        matchRecorded = false;
        updateTurnLabel();
    }

    private void updateTurnLabel() {
        tvJoueurQuiz.setText(joueurActuel.equals("❌")
            ? "Tour de " + playerXName + " ❌"
            : "Tour de " + playerOName + " ⭕");
    }

    private void afficherVueQuiz() {
        tvQuestion.setVisibility(android.view.View.VISIBLE);
        tvQuizTimer.setVisibility(android.view.View.VISIBLE);
        for (Button b : reponseBoutons) b.setVisibility(android.view.View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }

    private void cacherQuiz() {
        tvQuestion.setText("🌌 Clique sur une case pour jouer !");
        tvQuizTimer.setText("");
        for (Button b : reponseBoutons) b.setVisibility(android.view.View.GONE);
    }
}
