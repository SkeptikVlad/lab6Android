package com.example.pokedex.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.FavoriteEntity
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.ScreenState
import com.example.pokedex.ui.errorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoriteViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState<List<FavoriteEntity>>>(ScreenState.Loading)
    val state = _state.asStateFlow()
    private var job: Job? = null
    init { load() }

    fun load() {
        job?.cancel()
        _state.value = ScreenState.Loading
        job = viewModelScope.launch {
            try { repository.observeFavorites().collect { _state.value = ScreenState.Content(it) } }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }

    fun remove(item: FavoriteEntity) {
        viewModelScope.launch {
            try { repository.removeFavorite(item) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }
}
