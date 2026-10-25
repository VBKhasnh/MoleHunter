package com.example.molehunter;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private enum GameState {
        READY, PLAYING, PAUSED, GAME_OVER
    }

    private enum MoleType {
        NORMAL, BONUS, DANGER
    }

    private static final int HOLE_COUNT = 9;
    private static final long GAME_DURATION_MS = 60000L;
    // Default difficulty: Easy. Individual levels override these values.
    private long spawnIntervalMs = 1300L;
    private long moleVisibleMs = 1050L;
    private static final long TICK_MS = 100L;
    private static final long EFFECT_DURATION_MS = 650L;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Random random = new Random();

    private final MoleHoleView[] moleViews =
            new MoleHoleView[HOLE_COUNT];

    private TextView txtLevel;
    private TextView txtScore;
    private TextView txtTimer;
    private TextView txtCombo;
    private MaterialButton btnPause;

    private GameState gameState = GameState.READY;

    private Bitmap normalBitmap;
    private Bitmap bonusBitmap;
    private Bitmap dangerBitmap;

    private MoleType activeType = MoleType.NORMAL;

    private int score = 0;
    private int combo = 0;
    private int maxCombo = 0;
    private int hits = 0;
    private int misses = 0;
    private int activeHole = -1;

    private long remainingMs = GAME_DURATION_MS;
    private long deadlineMs;

    private ValueAnimator moleAnimator;
    private String difficulty = LevelSelectActivity.EASY;

    // SoundPool: hiệu ứng âm thanh ngắn.
    private SoundPool soundPool;
    private int soundNormal;
    private int soundBonus;
    private int soundBomb;

    private boolean normalSoundReady = false;
    private boolean bonusSoundReady = false;
    private boolean bombSoundReady = false;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (gameState != GameState.PLAYING) return;

            remainingMs = Math.max(
                    0L,
                    deadlineMs - SystemClock.uptimeMillis()
            );

            updateGameUI();

            if (remainingMs <= 0L) {
                finishGame();
            } else {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    private final Runnable hideRunnable =
            this::hideCurrentMole;

    private final Runnable spawnRunnable = new Runnable() {
        @Override
        public void run() {
            if (gameState != GameState.PLAYING) return;

            showRandomMole();

            handler.postDelayed(
                    this,
                    spawnIntervalMs
            );
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_game);

        txtLevel = findViewById(R.id.txtLevel);
        txtScore = findViewById(R.id.txtScore);
        txtTimer = findViewById(R.id.txtTimer);
        txtCombo = findViewById(R.id.txtCombo);
        btnPause = findViewById(R.id.btnPause);

        normalBitmap = BitmapFactory.decodeResource(
                getResources(),
                R.drawable.mouse_normal
        );

        bonusBitmap = BitmapFactory.decodeResource(
                getResources(),
                R.drawable.mouse_bonus
        );

        dangerBitmap = BitmapFactory.decodeResource(
                getResources(),
                R.drawable.mouse_danger
        );

        configureDifficulty();
        initializeSounds();

        int[] slotIds = {
                R.id.slot0, R.id.slot1, R.id.slot2,
                R.id.slot3, R.id.slot4, R.id.slot5,
                R.id.slot6, R.id.slot7, R.id.slot8
        };

        for (int i = 0; i < HOLE_COUNT; i++) {
            FrameLayout slot = findViewById(slotIds[i]);

            slot.removeAllViews();

            MoleHoleView view = new MoleHoleView(i);
            moleViews[i] = view;

            slot.addView(
                    view,
                    new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                    )
            );
        }

        btnPause.setOnClickListener(v -> {
            if (gameState == GameState.PLAYING) {
                pauseGame();
            } else if (gameState == GameState.PAUSED) {
                resumeGame();
            }
        });

        startNewGame();
    }

    // LevelSelectActivity sends the chosen difficulty through an Intent extra.
    // Missing/unknown values fall back to Easy (safe for direct launches).
    private void configureDifficulty() {
        String requestedDifficulty = getIntent().getStringExtra(
                LevelSelectActivity.EXTRA_DIFFICULTY
        );

        if (LevelSelectActivity.HARD.equals(requestedDifficulty)) {
            difficulty = LevelSelectActivity.HARD;
            spawnIntervalMs = 750L;
            moleVisibleMs = 600L;
            txtLevel.setText("MÀN 3 - HARD");
        } else if (LevelSelectActivity.MEDIUM.equals(requestedDifficulty)) {
            difficulty = LevelSelectActivity.MEDIUM;
            spawnIntervalMs = 1000L;
            moleVisibleMs = 800L;
            txtLevel.setText("MÀN 2 - MEDIUM");
        } else {
            difficulty = LevelSelectActivity.EASY;
            spawnIntervalMs = 1300L;
            moleVisibleMs = 1050L;
            txtLevel.setText("MÀN 1 - EASY");
        }
    }

    private void initializeSounds() {
        AudioAttributes attributes =
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(
                                AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener(
                (pool, sampleId, status) -> {
                    if (status != 0) return;

                    if (sampleId == soundNormal) {
                        normalSoundReady = true;
                    }

                    if (sampleId == soundBonus) {
                        bonusSoundReady = true;
                    }

                    if (sampleId == soundBomb) {
                        bombSoundReady = true;
                    }
                }
        );

        soundNormal = soundPool.load(
                this,
                R.raw.hit_normal,
                1
        );

        soundBonus = soundPool.load(
                this,
                R.raw.hit_bonus,
                1
        );

        soundBomb = soundPool.load(
                this,
                R.raw.hit_bomb,
                1
        );
    }

    private void playHitSound(MoleType type) {
        if (soundPool == null) return;

        // Honor the saved Settings screen switch on every hit.
        boolean soundEnabled = getSharedPreferences(
                SettingsActivity.PREFS_NAME, MODE_PRIVATE
        ).getBoolean(SettingsActivity.KEY_SOUND, true);
        if (!soundEnabled) return;

        int soundId;
        boolean ready;

        switch (type) {
            case BONUS:
                soundId = soundBonus;
                ready = bonusSoundReady;
                break;

            case DANGER:
                soundId = soundBomb;
                ready = bombSoundReady;
                break;

            case NORMAL:
            default:
                soundId = soundNormal;
                ready = normalSoundReady;
                break;
        }

        if (!ready || soundId <= 0) return;

        soundPool.play(
                soundId,
                0.85f,
                0.85f,
                1,
                0,
                1.0f
        );
    }

    private void startNewGame() {
        cancelScheduledTasks();
        clearAllMoles();

        score = 0;
        combo = 0;
        maxCombo = 0;
        hits = 0;
        misses = 0;

        remainingMs = GAME_DURATION_MS;
        gameState = GameState.READY;

        btnPause.setText("TẠM DỪNG");

        updateGameUI();
        resumeGame();
    }

    private void resumeGame() {
        if (gameState != GameState.READY
                && gameState != GameState.PAUSED) {
            return;
        }

        gameState = GameState.PLAYING;

        deadlineMs =
                SystemClock.uptimeMillis() + remainingMs;

        btnPause.setText("TẠM DỪNG");

        handler.post(timerRunnable);
        handler.post(spawnRunnable);
    }

    private void pauseGame() {
        if (gameState != GameState.PLAYING) return;

        remainingMs = Math.max(
                0L,
                deadlineMs - SystemClock.uptimeMillis()
        );

        gameState = GameState.PAUSED;

        cancelScheduledTasks();
        clearAllMoles();

        btnPause.setText("TIẾP TỤC");

        updateGameUI();
    }

    private void finishGame() {
        if (gameState == GameState.GAME_OVER) return;

        gameState = GameState.GAME_OVER;
        remainingMs = 0L;

        cancelScheduledTasks();
        clearAllMoles();
        updateGameUI();

        openResultScreen();
    }

    private void openResultScreen() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(LevelSelectActivity.EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(ResultActivity.EXTRA_SCORE, score);
        intent.putExtra(ResultActivity.EXTRA_HITS, hits);
        intent.putExtra(ResultActivity.EXTRA_MISSES, misses);
        intent.putExtra(ResultActivity.EXTRA_MAX_COMBO, maxCombo);

        startActivity(intent);
        finish();
    }

    private MoleType chooseMoleType() {
        int roll = random.nextInt(100);

        if (roll < 65) return MoleType.NORMAL;
        if (roll < 85) return MoleType.BONUS;

        return MoleType.DANGER;
    }

    private Bitmap getMoleBitmap(MoleType type) {
        switch (type) {
            case BONUS:
                return bonusBitmap;

            case DANGER:
                return dangerBitmap;

            case NORMAL:
            default:
                return normalBitmap;
        }
    }

    private void showRandomMole() {
        handler.removeCallbacks(hideRunnable);

        clearVisibleMoles();

        activeHole = random.nextInt(HOLE_COUNT);
        activeType = chooseMoleType();

        MoleHoleView view = moleViews[activeHole];

        view.setMoleBitmap(
                getMoleBitmap(activeType)
        );

        animateMole(view, 0f, 1f, 220L);

        handler.postDelayed(
                hideRunnable,
                moleVisibleMs
        );
    }

    private void hideCurrentMole() {
        if (activeHole == -1) return;

        int index = activeHole;
        activeHole = -1;

        MoleHoleView view = moleViews[index];

        animateMole(
                view,
                view.getMoleProgress(),
                0f,
                150L
        );
    }

    private void animateMole(
            MoleHoleView view,
            float from,
            float to,
            long duration
    ) {
        cancelMoleAnimation();

        ValueAnimator animator =
                ValueAnimator.ofFloat(from, to);

        moleAnimator = animator;

        animator.setDuration(duration);
        animator.setInterpolator(
                new DecelerateInterpolator()
        );

        animator.addUpdateListener(animation ->
                view.setMoleProgress(
                        (float) animation.getAnimatedValue()
                )
        );

        animator.start();
    }

    private void cancelMoleAnimation() {
        if (moleAnimator != null) {
            moleAnimator.cancel();
            moleAnimator = null;
        }
    }

    private void clearVisibleMoles() {
        cancelMoleAnimation();
        activeHole = -1;

        for (MoleHoleView view : moleViews) {
            if (view != null) {
                view.setMoleProgress(0f);
            }
        }
    }

    private void clearAllMoles() {
        clearVisibleMoles();

        for (MoleHoleView view : moleViews) {
            if (view != null) {
                view.clearEffect();
            }
        }
    }

    private void onSlotClicked(int index) {
        if (gameState != GameState.PLAYING) return;

        if (SystemClock.uptimeMillis() >= deadlineMs) {
            finishGame();
            return;
        }

        boolean hit = (index == activeHole);

        if (hit) {
            hits++;

            MoleType hitType = activeType;

            switch (hitType) {
                case NORMAL:
                    score += 10;
                    combo++;
                    break;

                case BONUS:
                    score += 30;
                    combo++;
                    break;

                case DANGER:
                    score = Math.max(0, score - 20);
                    combo = 0;
                    break;
            }

            maxCombo = Math.max(maxCombo, combo);

            handler.removeCallbacks(hideRunnable);

            hideCurrentMole();

            moleViews[index].showHitEffect(hitType);

            // Âm thanh phát ngay khi ghi nhận đập trúng.
            playHitSound(hitType);

        } else {
            misses++;
            combo = 0;
        }

        updateGameUI();
    }

    private void updateGameUI() {
        txtScore.setText(String.valueOf(score));

        long seconds =
                (remainingMs + 999L) / 1000L;

        txtTimer.setText(
                String.format(
                        Locale.getDefault(),
                        "%02d:%02d",
                        seconds / 60,
                        seconds % 60
                )
        );

        txtCombo.setText(
                String.format(
                        Locale.getDefault(),
                        "x%d",
                        combo
                )
        );
    }

    private void cancelScheduledTasks() {
        handler.removeCallbacks(timerRunnable);
        handler.removeCallbacks(spawnRunnable);
        handler.removeCallbacks(hideRunnable);

        cancelMoleAnimation();
    }

    @Override
    protected void onPause() {
        if (gameState == GameState.PLAYING) {
            pauseGame();
        }

        super.onPause();
    }

    @Override
    protected void onDestroy() {
        cancelScheduledTasks();
        clearAllMoles();

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        super.onDestroy();
    }

    private class MoleHoleView extends View {

        private final int holeIndex;

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint effectPaint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF grassRect = new RectF();
        private final RectF soilRect = new RectF();
        private final RectF holeRect = new RectF();
        private final RectF mouseRect = new RectF();

        private Bitmap mouseBitmap;
        private float progress = 0f;

        private String effectText = "";
        private int effectColor = Color.WHITE;
        private float effectProgress = 1f;
        private boolean showStars = false;
        private boolean shakeHole = false;

        private ValueAnimator effectAnimator;

        MoleHoleView(int index) {
            super(GameActivity.this);

            holeIndex = index;

            setClickable(true);

            setContentDescription(
                    "Hố chuột số " + (index + 1)
            );

            effectPaint.setTextAlign(
                    Paint.Align.CENTER
            );

            effectPaint.setTypeface(
                    android.graphics.Typeface.create(
                            "sans-serif-black",
                            android.graphics.Typeface.BOLD
                    )
            );
        }

        void setMoleBitmap(Bitmap bitmap) {
            mouseBitmap = bitmap;
            invalidate();
        }

        void setMoleProgress(float value) {
            progress = Math.max(
                    0f,
                    Math.min(1f, value)
            );

            invalidate();
        }

        float getMoleProgress() {
            return progress;
        }

        void showHitEffect(MoleType type) {
            clearEffect();

            switch (type) {
                case NORMAL:
                    effectText = "+10";
                    effectColor = Color.rgb(35, 155, 58);
                    showStars = false;
                    shakeHole = false;
                    break;

                case BONUS:
                    effectText = "+30";
                    effectColor = Color.rgb(255, 185, 0);
                    showStars = true;
                    shakeHole = false;
                    break;

                case DANGER:
                    effectText = "-20";
                    effectColor = Color.rgb(235, 48, 48);
                    showStars = false;
                    shakeHole = true;
                    break;
            }

            effectProgress = 0f;

            ValueAnimator animator =
                    ValueAnimator.ofFloat(0f, 1f);

            effectAnimator = animator;

            animator.setDuration(EFFECT_DURATION_MS);

            animator.setInterpolator(
                    new DecelerateInterpolator()
            );

            animator.addUpdateListener(animation -> {
                effectProgress =
                        (float) animation.getAnimatedValue();

                invalidate();
            });

            animator.start();
        }

        void clearEffect() {
            if (effectAnimator != null) {
                effectAnimator.cancel();
                effectAnimator = null;
            }

            effectProgress = 1f;
            effectText = "";
            showStars = false;
            shakeHole = false;

            invalidate();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    performClick();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    return true;

                default:
                    return true;
            }
        }

        @Override
        public boolean performClick() {
            super.performClick();

            onSlotClicked(holeIndex);

            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            if (w <= 0f || h <= 0f) return;

            float cx = w / 2f;
            float cy = h * 0.78f;

            float rx = w * 0.44f;
            float ry = h * 0.15f;

            grassRect.set(
                    cx - rx,
                    cy - ry,
                    cx + rx,
                    cy + ry
            );

            soilRect.set(
                    cx - rx * 0.94f,
                    cy - ry * 0.88f,
                    cx + rx * 0.94f,
                    cy + ry * 0.88f
            );

            holeRect.set(
                    cx - rx * 0.85f,
                    cy - ry * 0.68f,
                    cx + rx * 0.85f,
                    cy + ry * 0.68f
            );

            canvas.save();

            if (shakeHole && effectProgress < 0.40f) {
                float shakeX =
                        (float) Math.sin(
                                effectProgress * 90f
                        ) * w * 0.025f
                                * (1f - effectProgress);

                canvas.translate(shakeX, 0f);
            }

            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(255);

            paint.setColor(Color.rgb(56, 151, 66));
            canvas.drawOval(grassRect, paint);

            paint.setColor(Color.rgb(155, 103, 69));
            canvas.drawOval(soilRect, paint);

            paint.setShader(
                    new LinearGradient(
                            cx,
                            holeRect.top,
                            cx,
                            holeRect.bottom,
                            Color.rgb(30, 18, 15),
                            Color.rgb(90, 52, 37),
                            Shader.TileMode.CLAMP
                    )
            );

            canvas.drawOval(holeRect, paint);
            paint.setShader(null);

            float coverY = cy + ry * 0.05f;

            if (mouseBitmap != null && progress > 0f) {
                float aspect =
                        (float) mouseBitmap.getWidth()
                                / mouseBitmap.getHeight();

                float desiredHeight = h * 0.80f;
                float maxWidth = w * 0.94f;

                float mouseWidth = Math.min(
                        maxWidth,
                        desiredHeight * aspect
                );

                float mouseHeight =
                        mouseWidth / aspect;

                float hiddenTop =
                        coverY + h * 0.03f;

                float visibleTop =
                        h * 0.025f;

                float top =
                        hiddenTop
                                + (visibleTop - hiddenTop) * progress;

                mouseRect.set(
                        cx - mouseWidth / 2f,
                        top,
                        cx + mouseWidth / 2f,
                        top + mouseHeight
                );

                canvas.save();

                canvas.clipRect(
                        0f,
                        0f,
                        w,
                        coverY
                );

                paint.setAlpha(255);

                canvas.drawBitmap(
                        mouseBitmap,
                        null,
                        mouseRect,
                        paint
                );

                canvas.restore();
            }

            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);

            paint.setColor(Color.rgb(108, 69, 45));
            paint.setStrokeWidth(h * 0.058f);

            canvas.drawArc(
                    soilRect,
                    0f,
                    180f,
                    false,
                    paint
            );

            paint.setColor(Color.rgb(174, 118, 76));
            paint.setStrokeWidth(h * 0.035f);

            canvas.drawArc(
                    soilRect,
                    12f,
                    156f,
                    false,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);

            canvas.restore();

            drawHitEffect(canvas, w, h);
        }

        private void drawHitEffect(
                Canvas canvas,
                float w,
                float h
        ) {
            if (effectText.isEmpty()
                    || effectProgress >= 1f) {
                return;
            }

            float p = effectProgress;

            float centerX = w * 0.5f;

            float baselineY =
                    h * 0.50f - h * 0.25f * p;

            float scale = p < 0.20f
                    ? 0.75f + 1.7f * p
                    : 1.09f - 0.09f
                              * ((p - 0.20f) / 0.80f);

            int alpha = p < 0.60f
                    ? 255
                    : Math.max(
                    0,
                    (int) (
                            255f
                            * (1f - p) / 0.40f
                    )
            );

            canvas.save();

            canvas.scale(
                    scale,
                    scale,
                    centerX,
                    baselineY
            );

            effectPaint.setShader(null);
            effectPaint.setStyle(Paint.Style.FILL);

            effectPaint.setTextSize(
                    Math.min(w * 0.30f, h * 0.26f)
            );

            effectPaint.setFakeBoldText(true);

            effectPaint.setStyle(Paint.Style.STROKE);

            effectPaint.setStrokeWidth(
                    Math.max(2f, w * 0.028f)
            );

            effectPaint.setStrokeJoin(
                    Paint.Join.ROUND
            );

            effectPaint.setColor(Color.WHITE);
            effectPaint.setAlpha(alpha);

            canvas.drawText(
                    effectText,
                    centerX,
                    baselineY,
                    effectPaint
            );

            effectPaint.setStyle(Paint.Style.FILL);
            effectPaint.setColor(effectColor);
            effectPaint.setAlpha(alpha);

            canvas.drawText(
                    effectText,
                    centerX,
                    baselineY,
                    effectPaint
            );

            canvas.restore();

            if (showStars) {
                effectPaint.setStyle(Paint.Style.FILL);

                effectPaint.setColor(
                        Color.rgb(255, 215, 0)
                );

                effectPaint.setAlpha(alpha);

                effectPaint.setTextSize(
                        Math.min(w * 0.15f, h * 0.14f)
                );

                float spread =
                        w * (0.23f + 0.10f * p);

                canvas.drawText(
                        "\u2605",
                        centerX - spread,
                        baselineY - h * 0.06f,
                        effectPaint
                );

                canvas.drawText(
                        "\u2605",
                        centerX + spread,
                        baselineY + h * 0.04f,
                        effectPaint
                );
            }

            effectPaint.setAlpha(255);
        }
    }
}
