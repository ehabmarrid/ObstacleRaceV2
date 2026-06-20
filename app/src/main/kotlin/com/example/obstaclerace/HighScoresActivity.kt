package com.example.obstaclerace

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.obstaclerace.fragments.MapFragment
import com.example.obstaclerace.fragments.ScoresListFragment
import com.example.obstaclerace.model.ScoreRecord

class HighScoresActivity : AppCompatActivity(), ScoresListFragment.OnScoreSelectedListener {
    private val mapFragment = MapFragment()
    private val listFragment = ScoresListFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_high_scores)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.mapFragmentContainer, mapFragment)
                .replace(R.id.listFragmentContainer, listFragment)
                .commit()
        }
    }

    override fun onScoreSelected(score: ScoreRecord) {
        mapFragment.updateLocation(score.lat, score.lng)
    }
}
