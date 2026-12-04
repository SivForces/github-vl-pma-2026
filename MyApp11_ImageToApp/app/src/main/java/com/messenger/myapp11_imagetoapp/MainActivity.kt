package com.messenger.myapp11_imagetoapp

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat.enableEdgeToEdge
import androidx.core.view.WindowInsetsCompat
import com.messenger.myapp11_imagetoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // ViewBinding pro bezpečný přístup k prvkům z activity_main.xml
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Propojení XML layoutu s aktivitou
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Registrace "spouštěče", který otevře systémový výběr obsahu a počká na výsledek.
        // ActivityResultContracts.GetContent() vrátí Uri (adresu) vybraného souboru,
        // nebo null, pokud uživatel výběr zruší.
        val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            // Bezpečná kontrola: obrázek nastavíme jen tehdy, když uživatel opravdu něco vybral
            // (pokud zmáčkne Zpět, uri je null a původní obrázek v ImageView zůstane)
            uri?.let { selectedUri ->
                binding.ivImage.setImageURI(selectedUri)
            }
        }

        // Reakce na kliknutí na tlačítko "Vybrat obrázek"
        binding.btnTakeImage.setOnClickListener {
            // Spustí systémový výběr souborů s filtrem "image/*" (zobrazí pouze obrázky)
            getContent.launch("image/*")
        }

        // rotace na 90 stupnu
        binding.btnRotate.setOnClickListener {
            binding.ivImage.rotation += 90f
        }

//cernobile foto
        var isGray = false
        binding.btnGray.setOnClickListener {
            isGray = !isGray
            if (isGray) {
                val matrix = ColorMatrix().apply { setSaturation(0f) }
                binding.ivImage.colorFilter = ColorMatrixColorFilter(matrix)
            } else {
                binding.ivImage.clearColorFilter()
            }
        }
    }
}