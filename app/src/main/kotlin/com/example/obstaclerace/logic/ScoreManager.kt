package com.example.obstaclerace.logic

import android.content.Context
import android.content.SharedPreferences
import com.example.obstaclerace.model.ScoreRecord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ScoreManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveScore(score: ScoreRecord) {
        val scores = getHighScores().toMutableList()
        scores.add(score)
        scores.sortByDescending { it.score }
        
        val topScores = scores.take(MAX_SCORES)
        val json = gson.toJson(topScores)
        prefs.edit().putString(KEY_SCORES, json).apply()
    }

    fun getHighScores(): List<ScoreRecord> {
        val json = prefs.getString(KEY_SCORES, null) ?: return emptyList()
        val type = object : TypeToken<List<ScoreRecord>>() {}.type
        return gson.fromJson(json, type)
    }

    companion object {
        private const val PREFS_NAME = "ObstacleRacePrefs"
        private const val KEY_SCORES = "high_scores"
        private const val MAX_SCORES = 10

        @Volatile
        private var instance: ScoreManager? = null

        fun getInstance(context: Context): ScoreManager {
            return instance ?: synchronized(this) {
                instance ?: ScoreManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
