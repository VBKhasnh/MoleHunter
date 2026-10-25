
package com.example.molehunter;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class LevelSelectActivity extends AppCompatActivity {

    public static final String EXTRA_DIFFICULTY = "difficulty";

    public static final String EASY = "EASY";
    public static final String MEDIUM = "MEDIUM";
    public static final String HARD = "HARD";

    private MaterialButton btnEasy;
    private MaterialButton btnMedium;
    private MaterialButton btnHard;
    private MaterialButton btnBackLevels;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_level_select);

        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);
        btnBackLevels = findViewById(R.id.btnBackLevels);

        btnEasy.setOnClickListener(v -> openGame(EASY));

        btnMedium.setOnClickListener(v -> openGame(MEDIUM));

        btnHard.setOnClickListener(v -> openGame(HARD));

        btnBackLevels.setOnClickListener(v -> finish());
    }

    private void openGame(String difficulty) {
        Intent intent = new Intent(
                LevelSelectActivity.this,
                GameActivity.class
        );

        intent.putExtra(EXTRA_DIFFICULTY, difficulty);

        startActivity(intent);
    }
}
