package com.example.pokedex.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.FavoriteEntity
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.ScreenState
import com.example.pokedex.ui.errorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: PokemonRepository, private val key: String) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState<PokemonDetailEntity>>(ScreenState.Loading)
    val state = _state.asStateFlow()
    private val _preview = MutableStateFlow<FavoriteEntity?>(null)
    val preview = _preview.asStateFlow()
    private val _favorite = MutableStateFlow(false)
    val favorite = _favorite.asStateFlow()
    private val _actionError = MutableStateFlow<String?>(null)
    val actionError = _actionError.asStateFlow()
    private var loadJob: Job? = null
    private var favoriteJob: Job? = null
    init { load() }

    fun load() {
        loadJob?.cancel()
        _state.value = ScreenState.Loading
        loadJob = viewModelScope.launch {
            try {
                _preview.value = key.toIntOrNull()?.let { repository.getFavorite(it) }
                val pokemon = repository.getDetail(key)
                _state.value = ScreenState.Content(pokemon)
                favoriteJob?.cancel()
                favoriteJob = viewModelScope.launch { repository.isFavorite(pokemon.id).collect { _favorite.value = it } }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }

    fun toggleFavorite() {
        val item = (_state.value as? ScreenState.Content)?.data ?: return
        viewModelScope.launch {
            try { repository.toggleFavorite(item); _actionError.value = null }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _actionError.value = errorMessage(e) }
        }
    }
}
