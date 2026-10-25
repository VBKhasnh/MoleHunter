
package com.example.molehunter;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface GameRecordDao {

    @Insert
    long insert(GameRecord record);

    @Query(
            "SELECT * FROM game_records " +
                    "ORDER BY playedAt DESC, id DESC"
    )
    List<GameRecord> getAllRecords();

    @Query(
            "SELECT * FROM game_records " +
                    "ORDER BY score DESC, id ASC LIMIT 10"
    )
    List<GameRecord> getTop10Records();

    @Query(
            "SELECT * FROM game_records " +
                    "WHERE difficulty = :difficulty " +
                    "ORDER BY score DESC, id ASC LIMIT 10"
    )
    List<GameRecord> getTop10RecordsByDifficulty(
            String difficulty
    );

    @Query("SELECT MAX(score) FROM game_records")
    Integer getHighScore();

    @Query("SELECT COUNT(*) FROM game_records")
    int getTotalGames();

    @Query("SELECT AVG(accuracy) FROM game_records")
    Double getAverageAccuracy();

    @Query(
            "SELECT * FROM game_records " +
                    "WHERE difficulty = :difficulty " +
                    "ORDER BY score DESC LIMIT 1"
    )
    GameRecord getBestRecordByDifficulty(
            String difficulty
    );
}
