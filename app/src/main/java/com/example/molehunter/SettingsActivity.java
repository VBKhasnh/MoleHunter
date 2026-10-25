
package com.example.molehunter;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "MoleHunterSettings";
    public static final String KEY_SOUND = "sound_enabled";
    public static final String KEY_VIBRATION = "vibration_enabled";

    private MaterialSwitch switchSound;
    private MaterialSwitch switchVibration;
    private MaterialButton btnBackSettings;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        switchSound = findViewById(R.id.switchSound);
        switchVibration = findViewById(R.id.switchVibration);
        btnBackSettings = findViewById(R.id.btnBackSettings);

        preferences = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
        );

        boolean soundEnabled = preferences.getBoolean(
                KEY_SOUND,
                true
        );

        boolean vibrationEnabled = preferences.getBoolean(
                KEY_VIBRATION,
                false
        );

        switchSound.setChecked(soundEnabled);
        switchVibration.setChecked(vibrationEnabled);

        switchSound.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    preferences.edit()
                            .putBoolean(KEY_SOUND, isChecked)
                            .apply();
                }
        );

        switchVibration.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    preferences.edit()
                            .putBoolean(KEY_VIBRATION, isChecked)
                            .apply();
                }
        );

        btnBackSettings.setOnClickListener(v -> finish());
    }
}
