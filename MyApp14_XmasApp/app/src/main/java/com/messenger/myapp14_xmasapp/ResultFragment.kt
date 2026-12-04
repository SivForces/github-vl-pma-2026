package com.messenger.myapp14_xmasapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class ResultFragment : Fragment(R.layout.fragment_result) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val score = arguments?.getInt("score") ?: 0
        view.findViewById<TextView>(R.id.score).text = "🎁 $score"
        view.findViewById<TextView>(R.id.best).text =
            "🏆 Top: ${Scores.best(requireContext())}"

        view.findViewById<Button>(R.id.btnAgain).setOnClickListener {
            findNavController().navigate(R.id.action_result_to_game)
        }
        view.findViewById<Button>(R.id.btnMenu).setOnClickListener {
            findNavController().navigate(R.id.action_result_to_menu)
        }
    }
}