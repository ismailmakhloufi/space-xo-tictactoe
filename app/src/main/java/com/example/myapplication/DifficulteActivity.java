package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class DifficulteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulte);

        ((LinearLayout) findViewById(R.id.btnFacile)).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("robot", true);
            intent.putExtra("difficulte", "facile");
            startActivity(intent);
        });

        ((LinearLayout) findViewById(R.id.btnMoyen)).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("robot", true);
            intent.putExtra("difficulte", "moyen");
            startActivity(intent);
        });

        ((LinearLayout) findViewById(R.id.btnDifficile)).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("robot", true);
            intent.putExtra("difficulte", "difficile");
            startActivity(intent);
        });
    }
}
