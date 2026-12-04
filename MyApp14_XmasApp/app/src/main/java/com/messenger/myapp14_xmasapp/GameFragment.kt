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
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.messenger.myapp14_xmasapp.databinding.FragmentGameBinding

class GameFragment : Fragment(R.layout.fragment_game) {

    private var _b: FragmentGameBinding? = null
    private val b get() = _b!!

    private class Item(val view: TextView, val lane: Int, val isGift: Boolean)

    private val handler = Handler(Looper.getMainLooper())
    private val items = mutableListOf<Item>()
    private var lane = 1          // 0, 1, 2
    private var score = 0
    private var lives = 3
    private var tick = 0
    private var running = false

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            update()
            if (running) handler.postDelayed(this, 16)   // ~60 fps
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentGameBinding.bind(view)
        showInfo()

        // left touch - to the left, right - to the right
        b.root.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) {
                lane = if (e.x < b.root.width / 2) maxOf(0, lane - 1) else minOf(2, lane + 1)
                moveSanta()
            }
            true
        }
        b.root.post { moveSanta() }   // wait
    }

    override fun onResume() {
        super.onResume()
        running = true
        handler.post(loop)
    }

    override fun onPause() {
        stopLoop()                    // do not play in the background
        super.onPause()
    }

    private fun stopLoop() {
        running = false
        handler.removeCallbacks(loop)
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
        }
        b.root.addView(tv, b.root.indexOfChild(b.damage))
        items.add(Item(tv, itemLane, isGift))
    }

    private fun update() {
        tick++
        if (tick % 50 == 0) spawn()

        val speed = 8f + score * 0.3f               // faster
        val iter = items.iterator()
        while (iter.hasNext()) {
            val item = iter.next()
            val tv = item.view
            tv.y += speed

            val touchesSanta = item.lane == lane &&
                    tv.y + tv.height >= b.santa.y &&
                    tv.y <= b.santa.y + b.santa.height

            if (touchesSanta) {
                if (item.isGift) score++ else { lives--; flashDamage() }
                b.root.removeView(tv); iter.remove()
                showInfo()
                if (lives <= 0) { gameOver(); return }
            } else if (tv.y > b.root.height) {      // skipped
                b.root.removeView(tv); iter.remove()
            }
        }
    }

    private fun flashDamage() {
        b.damage.animate().cancel()
        b.damage.alpha = 1f
        b.damage.animate().alpha(0f).setDuration(450).start()
    }

    private fun showInfo() { b.info.text = "🎁 $score   ❤️ $lives" }

    private fun gameOver() {
        stopLoop()
        Scores.save(requireContext(), score)
        findNavController().navigate(
            R.id.action_game_to_result,
            bundleOf("score" to score)
        )
    }

    override fun onDestroyView() {
        b.damage.animate().cancel()
        stopLoop()
        items.clear()
        _b = null
        super.onDestroyView()
    }
}