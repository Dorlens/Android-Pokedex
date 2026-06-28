package com.example.pokdex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokdex.data.PokemonRepository
import com.example.pokdex.model.PokemonSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PokemonListUiState {
    data object Loading : PokemonListUiState
    data class Error(val message: String) : PokemonListUiState
    data class Success(val pokemon: List<PokemonSummary>) : PokemonListUiState
}

class PokemonListViewModel(private val repository: PokemonRepository) : ViewModel() {

    val uiState: StateFlow<PokemonListUiState> = repository.observePokemon()
        .map { list ->
            if (list.isEmpty()) {
                refresh()
                PokemonListUiState.Loading
            } else {
                PokemonListUiState.Success(list)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PokemonListUiState.Loading
        )

    fun refresh() {
        viewModelScope.launch {
            try {
                repository.refreshList()
            } catch (e: Exception) {
                // If the list is already loaded, we don't switch to Error state
                // since observePokemon() is still feeding us the cached data.
            }
        }
    }

    class Factory(private val repository: PokemonRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PokemonListViewModel(repository) as T
        }
    }
}
