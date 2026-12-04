package com.messenger.myapp12_navigation

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.messenger.myapp12_navigation.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var secretNumber = 0
    private var attempts = 0

    // Horní hranice rozsahu (podle zvolené obtížnosti)
    private var maxNumber = 10

    // Historie tipů v aktuální hře
    private val history = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        newGame()

        // Změna obtížnosti = nová hra s jiným rozsahem
        binding.rgLevel.setOnCheckedChangeListener { _, checkedId ->
            maxNumber = when (checkedId) {
                R.id.rb50 -> 50
                R.id.rb100 -> 100
                else -> 10
            }
            newGame()
        }

        // Nová hra kdykoliv uprostřed hry
        binding.btnNewGame.setOnClickListener {
            newGame()
        }

        binding.btnCheck.setOnClickListener {
            val guess = binding.etGuess.text.toString().toIntOrNull()

            if (guess == null) {
                Toast.makeText(this, "Musíš zadat číslo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (guess !in 1..maxNumber) {
                Toast.makeText(this, "Zadej číslo od 1 do $maxNumber!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            attempts++
            history.add(guess)

            when {
                guess == secretNumber -> {
                    val result = "Správně :-) Počet pokusů: $attempts"
                    newGame()
                    // Zpráva o výhře zůstane na obrazovce nad novou hrou
                    binding.tvInfo.text = result
                    binding.etGuess.text.clear()
                    return@setOnClickListener
                }
                guess < secretNumber ->
                    Toast.makeText(this, "Vedle! Zkus větší číslo.", Toast.LENGTH_SHORT).show()
                else ->
                    Toast.makeText(this, "Vedle! Zkus menší číslo.", Toast.LENGTH_SHORT).show()
            }

            updateInfo()
            binding.etGuess.text.clear()
        }
    }

    // Nová hra: nové číslo, vynulované pokusy a historie
    private fun newGame() {
        secretNumber = Random.nextInt(1, maxNumber + 1)
        attempts = 0
        history.clear()
        binding.tvTitle.text = "Uhádni číslo v intervalu 1 až $maxNumber"
        binding.etGuess.text.clear()
        updateInfo()
    }

    // Zobrazí počet pokusů a historii tipů v TextView
    private fun updateInfo() {
        binding.tvInfo.text = "Pokusy: $attempts\nTipy: ${history.joinToString(", ")}"
    }
}