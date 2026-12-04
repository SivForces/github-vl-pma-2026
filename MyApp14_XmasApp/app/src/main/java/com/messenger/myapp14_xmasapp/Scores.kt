package com.messenger.myapp14_xmasapp

import android.content.Context

object Scores {
    private fun prefs(c: Context) = c.getSharedPreferences("xmas", Context.MODE_PRIVATE)

    fun best(c: Context) = prefs(c).getInt("best", 0)
    fun last(c: Context) = prefs(c).getInt("last", 0)

    fun save(c: Context, score: Int) {
        prefs(c).edit()
            .putInt("last", score)
            .putInt("best", maxOf(score, best(c)))
            .apply()
    }
}