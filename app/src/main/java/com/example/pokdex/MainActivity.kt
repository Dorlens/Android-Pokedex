package com.example.pokdex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pokdex.data.providePokemonRepository
import com.example.pokdex.ui.theme.PokéDexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = providePokemonRepository(this)

        setContent {
            PokéDexTheme {
                PokedexApp(repository)
            }
        }
    }
}
