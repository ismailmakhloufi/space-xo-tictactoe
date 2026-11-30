package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class SelectionQuizActivity extends AppCompatActivity {

    private String playerXName = "Joueur X";
    private String playerOName = "Joueur O";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection_quiz);

        playerXName = getIntent().getStringExtra("PLAYER_X") != null
            ? getIntent().getStringExtra("PLAYER_X") : "Joueur X";
        playerOName = getIntent().getStringExtra("PLAYER_O") != null
            ? getIntent().getStringExtra("PLAYER_O") : "Joueur O";

        ((LinearLayout) findViewById(R.id.btnMaths)).setOnClickListener(v -> startQuiz("maths"));
        ((LinearLayout) findViewById(R.id.btnCulture)).setOnClickListener(v -> startQuiz("culture"));
        ((LinearLayout) findViewById(R.id.btnTunisie)).setOnClickListener(v -> startQuiz("tunisie"));
        ((LinearLayout) findViewById(R.id.btnMelange)).setOnClickListener(v -> startQuiz("melange"));
    }

    private void startQuiz(String type) {
        Intent intent = new Intent(this, QuizGameActivity.class);
        intent.putExtra("type", type);
        intent.putExtra("PLAYER_X", playerXName);
        intent.putExtra("PLAYER_O", playerOName);
        startActivity(intent);
    }
}
