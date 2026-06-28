package com.example.pokdex

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.pokdex.data.PokemonRepository
import com.example.pokdex.data.FakePokemonRepository
import com.example.pokdex.ui.DetailScreen
import com.example.pokdex.ui.ListScreen
import com.example.pokdex.ui.theme.PokéDexTheme
import kotlinx.serialization.Serializable

@Serializable
sealed interface PokemonNavKey : NavKey {
    @Serializable
    data object ListKey : PokemonNavKey
    @Serializable
    data class DetailKey(val name: String) : PokemonNavKey
}

@Composable
fun PokedexApp(repository: PokemonRepository) {
    val backStack = rememberNavBackStack(PokemonNavKey.ListKey)

    NavDisplay(backStack = backStack) { key ->
        NavEntry(key) {
            when (key) {
                is PokemonNavKey.ListKey -> {
                    ListScreen(
                        repository = repository
                    ) { name ->
                        backStack.add(PokemonNavKey.DetailKey(name))
                    }
                }
                is PokemonNavKey.DetailKey -> {
                    DetailScreen(
                        name = key.name,
                        repository = repository,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokedexAppPreview() {
    PokéDexTheme {
        PokedexApp(repository = FakePokemonRepository())
    }
}
