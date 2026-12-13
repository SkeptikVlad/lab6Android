package com.example.pokedex.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.fragment.findNavController
import com.example.pokedex.data.network.PokemonStat
import com.example.pokedex.ui.*
import com.google.gson.Gson

class DetailFragment : ComposeFragment() {
    private val model: DetailViewModel by viewModels {
        viewModelFactory { initializer { DetailViewModel(app.repository, requireArguments().getString("key")!!) } }
    }

    @Composable
    override fun Content() {
        val state by model.state.collectAsStateWithLifecycle()
        val preview by model.preview.collectAsStateWithLifecycle()
        val favorite by model.favorite.collectAsStateWithLifecycle()
        val actionError by model.actionError.collectAsStateWithLifecycle()
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { findNavController().popBackStack() }) { Text("Назад") }
            if (state !is ScreenState.Content) preview?.let {
                Text(it.name, style = MaterialTheme.typography.headlineMedium)
                Sprite(app.sprites, it.pokemonId, it.name, 150)
            }
            when (val current = state) {
                ScreenState.Loading -> { CircularProgressIndicator(); Text("Загрузка деталей…") }
                is ScreenState.Error -> ErrorView(current.message, model::load)
                is ScreenState.Content -> {
                    val pokemon = current.data
                    val stats = remember(pokemon.statsJson) { Gson().fromJson(pokemon.statsJson, Array<PokemonStat>::class.java).toList() }
                    Text("#${pokemon.id} ${pokemon.name}", style = MaterialTheme.typography.headlineMedium)
                    Sprite(app.sprites, pokemon.id, pokemon.name, 180, pokemon.cachedAt)
                    Text("Типы: ${pokemon.types}")
                    Text("Рост: ${pokemon.height / 10.0} м")
                    Text("Вес: ${pokemon.weight / 10.0} кг")
                    HorizontalDivider()
                    Text("Характеристики", style = MaterialTheme.typography.titleLarge)
                    stats.forEach { stat -> Text("${stat.stat.name}: ${stat.baseStat}") }
                    Button(onClick = model::toggleFavorite) { Text(if (favorite) "В избранном — убрать" else "В избранное") }
                    actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
