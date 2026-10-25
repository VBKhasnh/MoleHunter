
package com.example.molehunter;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_SCORE = "result_score";
    public static final String EXTRA_HITS = "result_hits";
    public static final String EXTRA_MISSES = "result_misses";
    public static final String EXTRA_MAX_COMBO = "result_max_combo";

    private static final String TAG = "MoleHunterDB";
    private static final String STATE_SAVE_STARTED =
            "game_record_save_started";

    private TextView txtResultLevel;
    private TextView txtResultScore;
    private TextView txtResultStars;
    private TextView txtResultRank;
    private TextView txtResultHits;
    private TextView txtResultMisses;
    private TextView txtResultAccuracy;
    private TextView txtResultCombo;

    private MaterialButton btnResultReplay;
    private MaterialButton btnResultHome;

    private String difficulty;
    private int score;
    private int hits;
    private int misses;
    private int maxCombo;
    private double accuracy;

    private boolean saveStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_result);

        initializeViews();
        readResultData();
        displayResult();
        initializeButtons();

        if (savedInstanceState != null) {
            saveStarted = savedInstanceState.getBoolean(
                    STATE_SAVE_STARTED,
                    false
            );
        }

        if (!saveStarted) {
            saveStarted = true;
            saveGameRecord();
        }
    }

    private void initializeViews() {
        txtResultLevel = findViewById(R.id.txtResultLevel);
        txtResultScore = findViewById(R.id.txtResultScore);
        txtResultStars = findViewById(R.id.txtResultStars);
        txtResultRank = findViewById(R.id.txtResultRank);
        txtResultHits = findViewById(R.id.txtResultHits);
        txtResultMisses = findViewById(R.id.txtResultMisses);
        txtResultAccuracy = findViewById(R.id.txtResultAccuracy);
        txtResultCombo = findViewById(R.id.txtResultCombo);

        btnResultReplay = findViewById(R.id.btnResultReplay);
        btnResultHome = findViewById(R.id.btnResultHome);
    }

    private void readResultData() {
        Intent intent = getIntent();

        difficulty = intent.getStringExtra(
                LevelSelectActivity.EXTRA_DIFFICULTY
        );

        if (!LevelSelectActivity.MEDIUM.equals(difficulty)
                && !LevelSelectActivity.HARD.equals(difficulty)) {
            difficulty = LevelSelectActivity.EASY;
        }

        score = Math.max(
                0,
                intent.getIntExtra(EXTRA_SCORE, 0)
        );

        hits = Math.max(
                0,
                intent.getIntExtra(EXTRA_HITS, 0)
        );

        misses = Math.max(
                0,
                intent.getIntExtra(EXTRA_MISSES, 0)
        );

        maxCombo = Math.max(
                0,
                intent.getIntExtra(EXTRA_MAX_COMBO, 0)
        );

        long totalAttempts = (long) hits + misses;

        accuracy = totalAttempts > 0
                ? hits * 100.0 / totalAttempts
                : 0.0;
    }

    private void displayResult() {
        String levelName;

        switch (difficulty) {
            case LevelSelectActivity.MEDIUM:
                levelName = "MÀN 2 - MEDIUM";
                break;

            case LevelSelectActivity.HARD:
                levelName = "MÀN 3 - HARD";
                break;

            default:
                levelName = "MÀN 1 - EASY";
                break;
        }

        txtResultLevel.setText(levelName);
        txtResultScore.setText(String.valueOf(score));
        txtResultHits.setText(String.valueOf(hits));
        txtResultMisses.setText(String.valueOf(misses));

        txtResultAccuracy.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        accuracy
                )
        );

        txtResultCombo.setText(
                String.format(
                        Locale.getDefault(),
                        "x%d",
                        maxCombo
                )
        );

        updateRanking();
    }

    private void updateRanking() {
        int stars;

        if (hits == 0) {
            stars = 0;
        } else if (accuracy >= 80.0 && score >= 300) {
            stars = 3;
        } else if (accuracy >= 60.0 && score >= 150) {
            stars = 2;
        } else {
            stars = 1;
        }

        switch (stars) {
            case 3:
                txtResultStars.setText("★★★");
                txtResultRank.setText("XUẤT SẮC");
                break;

            case 2:
                txtResultStars.setText("★★☆");
                txtResultRank.setText("RẤT TỐT");
                break;

            case 1:
                txtResultStars.setText("★☆☆");
                txtResultRank.setText("HOÀN THÀNH");
                break;

            default:
                txtResultStars.setText("☆☆☆");
                txtResultRank.setText("CỐ GẮNG LÊN!");
                break;
        }
    }

    private void saveGameRecord() {
        GameRecord record = new GameRecord(
                difficulty,
                score,
                hits,
                misses,
                maxCombo,
                accuracy,
                System.currentTimeMillis()
        );

        AppDatabase database = AppDatabase.getInstance(
                getApplicationContext()
        );

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            try {
                long recordId = database
                        .gameRecordDao()
                        .insert(record);

                Log.d(
                        TAG,
                        "Saved game record, ID = " + recordId
                );

            } catch (Exception e) {
                Log.e(TAG, "Failed to save game record", e);

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(
                                this,
                                "Không thể lưu kết quả trận đấu",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        });

        executor.shutdown();
    }

    private void initializeButtons() {
        btnResultReplay.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ResultActivity.this,
                    GameActivity.class
            );

            intent.putExtra(
                    LevelSelectActivity.EXTRA_DIFFICULTY,
                    difficulty
            );

            startActivity(intent);
            finish();
        });

        btnResultHome.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ResultActivity.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(
                STATE_SAVE_STARTED,
                saveStarted
        );

        super.onSaveInstanceState(outState);
    }
}
