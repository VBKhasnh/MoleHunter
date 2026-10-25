
package com.example.molehunter;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "MoleHunterProfile";

    private TextView txtTotalGames;
    private TextView txtHighScore;
    private TextView txtAverageScore;
    private TextView txtAverageAccuracy;
    private TextView txtEmptyHistory;

    private LinearLayout historyContainer;
    private MaterialButton btnBackProfile;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        initializeViews();

        btnBackProfile.setOnClickListener(v -> finish());

        loadProfileData();
    }

    private void initializeViews() {
        txtTotalGames = findViewById(
                R.id.txtProfileTotalGames
        );

        txtHighScore = findViewById(
                R.id.txtProfileHighScore
        );

        txtAverageScore = findViewById(
                R.id.txtProfileAverageScore
        );

        txtAverageAccuracy = findViewById(
                R.id.txtProfileAverageAccuracy
        );

        txtEmptyHistory = findViewById(
                R.id.txtProfileEmptyHistory
        );

        historyContainer = findViewById(
                R.id.historyContainer
        );

        btnBackProfile = findViewById(
                R.id.btnBackProfile
        );
    }

    private void loadProfileData() {

        executor.execute(() -> {
            try {
                AppDatabase database =
                        AppDatabase.getInstance(
                                getApplicationContext()
                        );

                List<GameRecord> records =
                        database.gameRecordDao()
                                .getAllRecords();

                // Copy the result for display.
                List<GameRecord> result =
                        new ArrayList<>(records);

                int totalGames = result.size();

                int highScore = 0;
                long totalScore = 0L;
                double totalAccuracy = 0.0;

                for (GameRecord record : result) {
                    highScore = Math.max(
                            highScore,
                            record.score
                    );

                    totalScore += record.score;
                    totalAccuracy += record.accuracy;
                }

                double averageScore =
                        totalGames > 0
                                ? totalScore * 1.0 / totalGames
                                : 0.0;

                double averageAccuracy =
                        totalGames > 0
                                ? totalAccuracy / totalGames
                                : 0.0;

                final int finalTotalGames = totalGames;
                final int finalHighScore = highScore;
                final double finalAverageScore = averageScore;
                final double finalAverageAccuracy =
                        averageAccuracy;

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    updateStatistics(
                            finalTotalGames,
                            finalHighScore,
                            finalAverageScore,
                            finalAverageAccuracy
                    );

                    displayHistory(result);
                });

                Log.d(
                        TAG,
                        "Loaded " + totalGames + " game records"
                );

            } catch (Exception e) {
                Log.e(TAG, "Failed to load profile", e);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            this,
                            "Không thể tải dữ liệu hồ sơ",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void updateStatistics(
            int totalGames,
            int highScore,
            double averageScore,
            double averageAccuracy
    ) {

        txtTotalGames.setText(
                String.valueOf(totalGames)
        );

        txtHighScore.setText(
                String.valueOf(highScore)
        );

        txtAverageScore.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f",
                        averageScore
                )
        );

        txtAverageAccuracy.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        averageAccuracy
                )
        );
    }

    private void displayHistory(List<GameRecord> records) {

        historyContainer.removeAllViews();

        if (records.isEmpty()) {
            txtEmptyHistory.setVisibility(View.VISIBLE);
            return;
        }

        txtEmptyHistory.setVisibility(View.GONE);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                );

        for (int i = 0; i < records.size(); i++) {
            GameRecord record = records.get(i);

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);

            item.setPadding(
                    dp(12),
                    dp(12),
                    dp(12),
                    dp(12)
            );

            LinearLayout.LayoutParams itemParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            itemParams.bottomMargin = dp(8);
            item.setLayoutParams(itemParams);

            android.graphics.drawable.GradientDrawable background =
                    new android.graphics.drawable.GradientDrawable();

            background.setColor(0xFFF4EACF);
            background.setCornerRadius(dp(14));
            background.setStroke(dp(1), 0xFFD8C99B);

            item.setBackground(background);

            TextView title = new TextView(this);

            title.setText(
                    String.format(
                            Locale.getDefault(),
                            "%s — %d điểm",
                            record.difficulty,
                            record.score
                    )
            );

            title.setTextColor(0xFF315B2E);
            title.setTextSize(17);
            title.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );

            item.addView(title);

            TextView details = new TextView(this);

            details.setText(
                    String.format(
                            Locale.getDefault(),
                            "Trúng: %d  |  Trượt: %d  |  Combo: x%d",
                            record.hits,
                            record.misses,
                            record.maxCombo
                    )
            );

            details.setTextColor(0xFF5A644F);
            details.setTextSize(13);

            LinearLayout.LayoutParams detailsParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            detailsParams.topMargin = dp(6);
            item.addView(details, detailsParams);

            TextView accuracy = new TextView(this);

            accuracy.setText(
                    String.format(
                            Locale.getDefault(),
                            "Độ chính xác: %.1f%%",
                            record.accuracy
                    )
            );

            accuracy.setTextColor(0xFF5A644F);
            accuracy.setTextSize(13);

            item.addView(accuracy);

            TextView date = new TextView(this);

            date.setText(
                    dateFormat.format(
                            new Date(record.playedAt)
                    )
            );

            date.setTextColor(0xFF777777);
            date.setTextSize(12);

            LinearLayout.LayoutParams dateParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            dateParams.topMargin = dp(6);
            item.addView(date, dateParams);

            historyContainer.addView(item);
        }
    }

    private int dp(int value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
