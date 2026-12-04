package com.messenger.myapp14_xmasapp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.os.postDelayed
import androidx.fragment.app.Fragment
import com.messenger.myapp14_xmasapp.databinding.FragmentGameBinding

class GameFragment : Fragment(R.layout.fragment_game) {

    private var _b: FragmentGameBinding? = null
    private val b get() = _b!!

    private val handler = Handler(Looper.getMainLooper())
    private val items = mutableListOf<TextView>()
    private var lane = 1      // 0, 1, 2
    private var score = 0
    private var lives = 3
    private var tick = 0

    private val loop = object : Runnable {
        override fun run() {
            update()
            handler.postDelayed(this, 16)   // ~60 per sec
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentGameBinding.bind(view)
        showInfo()

        // tap: left side of the screen - to the left and so on
        b.root.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) {
                lane = if (e.x < b.root.width / 2) maxOf(0, lane - 1) else minOf(2, lane + 1)
                moveSanta()
            }
            true
        }
        b.root.post { moveSanta() }   // wait, until we get the size
        handler.post(loop)
    }

    private fun laneW() = b.root.width / 3

    private fun moveSanta() {
        b.santa.x = lane * laneW() + (laneW() - b.santa.width) / 2f
    }

    private fun spawn() {
        val itemLane = (0..2).random()
        val isGift = (0..2).random() != 0           // 2 out of 3 - gifts
        val tv = TextView(requireContext()).apply {
            text = if (isGift) "🎁" else "👿"
            textSize = 36f
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(laneW(), ViewGroup.LayoutParams.WRAP_CONTENT)
            x = itemLane * laneW().toFloat()
            y = -150f
            tag = Pair(itemLane, isGift)
        }
        b.root.addView(tv)
        items.add(tv)
    }

    private fun update() {
        tick++
        if (tick % 50 == 0) spawn()

        val speed = 8f + score * 0.3f               // make it faster
        val it = items.iterator()
        while (it.hasNext()) {
            val tv = it.next()
            tv.y += speed
            val (itemLane, isGift) = tv.tag as Pair<Int, Boolean>

            val touchesSanta = itemLane == lane &&
                    tv.y + tv.height >= b.santa.y &&
                    tv.y <= b.santa.y + b.santa.height

            if (touchesSanta) {
                if (isGift) score++ else lives--
                b.root.removeView(tv); it.remove()
                showInfo()
                if (lives <= 0) { gameOver(); return }
            } else if (tv.y > b.root.height) {      // missed
                b.root.removeView(tv); it.remove()
            }
        }
    }

    private fun showInfo() { b.info.text = "🎁 $score   ❤️ $lives" }

    private fun gameOver() {
        handler.removeCallbacks(loop)
        findNavController().navigate(
            R.id.action_game_to_result,
            bundleOf("score" to score)
        )
    }

    override fun onDestroyView() {
        handler.removeCallbacks(loop)   // stop the cycle
        _b = null
        super.onDestroyView()
    }
}