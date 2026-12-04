package com.messenger.myapp14_xmasapp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecordsFragment : Fragment(R.layout.fragment_records) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.best).text =
            "Best result: ${Scores.best(requireContext())}"
        view.findViewById<TextView>(R.id.last).text =
            "Last result: ${Scores.last(requireContext())}"
    }
}