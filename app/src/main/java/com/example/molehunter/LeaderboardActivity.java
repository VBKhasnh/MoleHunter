
package com.example.molehunter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LeaderboardActivity extends AppCompatActivity {

    private static final String TAG = "MoleHunterLeaderboard";
    private static final String FILTER_ALL = "ALL";
    private static final String STATE_FILTER = "selected_filter";

    private static final int COLOR_GREEN = Color.rgb(47, 120, 55);
    private static final int COLOR_INACTIVE = Color.rgb(118, 141, 101);
    private static final int COLOR_DARK = Color.rgb(47, 82, 45);
    private static final int COLOR_SECONDARY = Color.rgb(100, 105, 91);

    private LinearLayout leaderboardContainer;
    private TextView txtLeaderboardStatus;

    private MaterialButton btnFilterAll;
    private MaterialButton btnFilterEasy;
    private MaterialButton btnFilterMedium;
    private MaterialButton btnFilterHard;
    private MaterialButton btnBackLeaderboard;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private String selectedFilter = FILTER_ALL;
    private int requestVersion = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_leaderboard);

        initializeViews();

        if (savedInstanceState != null) {
            selectedFilter = savedInstanceState.getString(
                    STATE_FILTER,
                    FILTER_ALL
            );
        }

        initializeButtons();
        updateFilterButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLeaderboard();
    }

    private void initializeViews() {
        leaderboardContainer = findViewById(
                R.id.leaderboardContainer
        );

        txtLeaderboardStatus = findViewById(
                R.id.txtLeaderboardStatus
        );

        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterEasy = findViewById(R.id.btnFilterEasy);
        btnFilterMedium = findViewById(R.id.btnFilterMedium);
        btnFilterHard = findViewById(R.id.btnFilterHard);

        btnBackLeaderboard = findViewById(
                R.id.btnBackLeaderboard
        );
    }

    private void initializeButtons() {
        btnFilterAll.setOnClickListener(
                v -> selectFilter(FILTER_ALL)
        );

        btnFilterEasy.setOnClickListener(
                v -> selectFilter(LevelSelectActivity.EASY)
        );

        btnFilterMedium.setOnClickListener(
                v -> selectFilter(LevelSelectActivity.MEDIUM)
        );

        btnFilterHard.setOnClickListener(
                v -> selectFilter(LevelSelectActivity.HARD)
        );

        btnBackLeaderboard.setOnClickListener(
                v -> finish()
        );
    }

    private void selectFilter(String filter) {
        selectedFilter = filter;
        updateFilterButtons();
        loadLeaderboard();
    }

    private void updateFilterButtons() {
        updateButtonStyle(
                btnFilterAll,
                FILTER_ALL.equals(selectedFilter)
        );

        updateButtonStyle(
                btnFilterEasy,
                LevelSelectActivity.EASY.equals(selectedFilter)
        );

        updateButtonStyle(
                btnFilterMedium,
                LevelSelectActivity.MEDIUM.equals(selectedFilter)
        );

        updateButtonStyle(
                btnFilterHard,
                LevelSelectActivity.HARD.equals(selectedFilter)
        );
    }

    private void updateButtonStyle(
            MaterialButton button,
            boolean selected
    ) {
        int background = selected
                ? COLOR_GREEN
                : COLOR_INACTIVE;

        button.setBackgroundTintList(
                ColorStateList.valueOf(background)
        );

        button.setTextColor(Color.WHITE);
        button.setAlpha(selected ? 1.0f : 0.82f);
    }

    private void loadLeaderboard() {
        final String filter = selectedFilter;
        final int currentRequest = ++requestVersion;

        txtLeaderboardStatus.setText(
                "Đang tải bảng xếp hạng..."
        );

        executor.execute(() -> {
            try {
                GameRecordDao dao = AppDatabase
                        .getInstance(getApplicationContext())
                        .gameRecordDao();

                List<GameRecord> records;

                if (FILTER_ALL.equals(filter)) {
                    records = dao.getTop10Records();
                } else {
                    records = dao.getTop10RecordsByDifficulty(
                            filter
                    );
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (currentRequest != requestVersion) {
                        return;
                    }

                    displayLeaderboard(records, filter);
                });

                Log.d(
                        TAG,
                        "Loaded " + records.size()
                                + " records for " + filter
                );

            } catch (Exception e) {
                Log.e(
                        TAG,
                        "Failed to load leaderboard",
                        e
                );

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (currentRequest != requestVersion) {
                        return;
                    }

                    leaderboardContainer.removeAllViews();

                    txtLeaderboardStatus.setText(
                            "Không thể tải bảng xếp hạng"
                    );
                });
            }
        });
    }

    private void displayLeaderboard(
            List<GameRecord> records,
            String filter
    ) {
        leaderboardContainer.removeAllViews();

        if (records.isEmpty()) {
            txtLeaderboardStatus.setText(
                    "Chưa có thành tích cho mục này"
            );

            TextView emptyText = new TextView(this);
            emptyText.setText(
                    "Hãy hoàn thành một trận đấu để "
                            + "xuất hiện trên bảng xếp hạng!"
            );

            emptyText.setTextColor(COLOR_DARK);
            emptyText.setTextSize(15);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(
                    dp(20), dp(40), dp(20), dp(40)
            );

            leaderboardContainer.addView(emptyText);
            return;
        }

        String filterLabel = FILTER_ALL.equals(filter)
                ? "TẤT CẢ CẤP ĐỘ"
                : filter;

        txtLeaderboardStatus.setText(
                String.format(
                        Locale.getDefault(),
                        "%s · %d THÀNH TÍCH",
                        filterLabel,
                        records.size()
                )
        );

        for (int i = 0; i < records.size(); i++) {
            addLeaderboardItem(
                    i + 1,
                    records.get(i)
            );
        }
    }

    private void addLeaderboardItem(
            int position,
            GameRecord record
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        card.setPadding(
                dp(12),
                dp(14),
                dp(12),
                dp(14)
        );

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(
                position == 1
                        ? Color.rgb(255, 241, 192)
                        : Color.rgb(255, 248, 225)
        );

        background.setCornerRadius(dp(16));

        background.setStroke(
                dp(1),
                position == 1
                        ? Color.rgb(218, 176, 75)
                        : Color.rgb(223, 210, 170)
        );

        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(9);

        // Ranking position
        TextView rankView = new TextView(this);

        String rankText;

        switch (position) {
            case 1:
                rankText = "1";
                break;
            case 2:
                rankText = "2";
                break;
            case 3:
                rankText = "3";
                break;
            default:
                rankText = String.valueOf(position);
                break;
        }

        rankView.setText(rankText);
        rankView.setGravity(Gravity.CENTER);
        rankView.setTextSize(24);
        rankView.setTypeface(
                null,
                Typeface.BOLD
        );

        int rankColor;

        switch (position) {
            case 1:
                rankColor = Color.rgb(199, 139, 0);
                break;
            case 2:
                rankColor = Color.rgb(111, 119, 131);
                break;
            case 3:
                rankColor = Color.rgb(166, 95, 48);
                break;
            default:
                rankColor = COLOR_GREEN;
                break;
        }

        rankView.setTextColor(rankColor);

        LinearLayout.LayoutParams rankParams =
                new LinearLayout.LayoutParams(
                        dp(42),
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        card.addView(rankView, rankParams);

        // Information section
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );

        infoParams.leftMargin = dp(8);

        TextView scoreView = new TextView(this);
        scoreView.setText(
                record.score + " ĐIỂM"
        );

        scoreView.setTextSize(19);
        scoreView.setTypeface(
                null,
                Typeface.BOLD
        );
        scoreView.setTextColor(COLOR_DARK);

        info.addView(scoreView);

        TextView difficultyView = new TextView(this);

        difficultyView.setText(
                "Cấp độ: " + record.difficulty
        );

        difficultyView.setTextSize(13);
        difficultyView.setTextColor(COLOR_SECONDARY);

        info.addView(difficultyView);

        TextView accuracyView = new TextView(this);

        accuracyView.setText(
                String.format(
                        Locale.getDefault(),
                        "Chính xác: %.1f%% · Combo x%d",
                        record.accuracy,
                        record.maxCombo
                )
        );

        accuracyView.setTextSize(12);
        accuracyView.setTextColor(COLOR_SECONDARY);

        info.addView(accuracyView);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                );

        TextView dateView = new TextView(this);

        dateView.setText(
                dateFormat.format(
                        new Date(record.playedAt)
                )
        );

        dateView.setTextSize(11);
        dateView.setTextColor(COLOR_SECONDARY);

        info.addView(dateView);

        card.addView(info, infoParams);

        leaderboardContainer.addView(
                card,
                cardParams
        );
    }

    private int dp(int value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(
                STATE_FILTER,
                selectedFilter
        );

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
