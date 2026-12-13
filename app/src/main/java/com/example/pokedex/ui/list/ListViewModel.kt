package com.example.pokedex.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.ScreenState
import com.example.pokedex.ui.errorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ListViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState<List<PokemonListEntity>>>(ScreenState.Loading)
    val state = _state.asStateFlow()
    private val _offset = MutableStateFlow(0)
    val offset = _offset.asStateFlow()
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    private var job: Job? = null

    init { load() }
    fun setQuery(value: String) { _query.value = value }
    fun next() { _offset.value += 20; load() }
    fun previous() { _offset.value = (_offset.value - 20).coerceAtLeast(0); load() }
    fun refresh() { load(true) }
    fun retry() { load() }

    private fun load(refresh: Boolean = false) {
        job?.cancel()
        val page = _offset.value
        _state.value = ScreenState.Loading
        job = viewModelScope.launch {
            try {
                repository.getListPage(page, refresh)
                repository.observeListPage(page).collect { _state.value = ScreenState.Content(it) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }
}
