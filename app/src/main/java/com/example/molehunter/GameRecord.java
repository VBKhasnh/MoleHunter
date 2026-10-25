
package com.example.molehunter;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "game_records")
public class GameRecord {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String difficulty;
    public int score;
    public int hits;
    public int misses;
    public int maxCombo;
    public double accuracy;
    public long playedAt;

    public GameRecord(
            String difficulty,
            int score,
            int hits,
            int misses,
            int maxCombo,
            double accuracy,
            long playedAt
    ) {
        this.difficulty = difficulty;
        this.score = score;
        this.hits = hits;
        this.misses = misses;
        this.maxCombo = maxCombo;
        this.accuracy = accuracy;
        this.playedAt = playedAt;
    }
}
