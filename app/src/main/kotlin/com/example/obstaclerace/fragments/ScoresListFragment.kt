package com.example.obstaclerace.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.obstaclerace.R
import com.example.obstaclerace.logic.ScoreManager
import com.example.obstaclerace.model.ScoreRecord

class ScoresListFragment : Fragment() {
    private var listener: OnScoreSelectedListener? = null

    interface OnScoreSelectedListener {
        fun onScoreSelected(score: ScoreRecord)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnScoreSelectedListener) {
            listener = context
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_scores_list, container, false)
        val containerLayout = view.findViewById<LinearLayout>(R.id.scoresListContainer)

        val scores = ScoreManager.getInstance(requireContext()).getHighScores()

        for ((index, score) in scores.withIndex()) {
            val itemView = inflater.inflate(R.layout.item_score, containerLayout, false)
            val rankText = itemView.findViewById<TextView>(R.id.rankText)
            val scoreText = itemView.findViewById<TextView>(R.id.scoreText)

            rankText.text = "${index + 1}."
            scoreText.text = "Score: ${score.score} (Dist: ~)"

            itemView.setOnClickListener {
                listener?.onScoreSelected(score)
            }

            containerLayout.addView(itemView)
        }

        return view
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}
