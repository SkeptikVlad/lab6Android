package com.example.pokedex.ui.favorite

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.fragment.findNavController
import com.example.pokedex.R
import com.example.pokedex.ui.*

class FavoriteFragment : ComposeFragment() {
    private val model: FavoriteViewModel by viewModels { viewModelFactory { initializer { FavoriteViewModel(app.repository) } } }

    @Composable
    override fun Content() {
        val state by model.state.collectAsStateWithLifecycle()
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Избранное", style = MaterialTheme.typography.headlineMedium)
            OutlinedButton(onClick = { findNavController().popBackStack() }) { Text("Назад") }
            when (val current = state) {
                ScreenState.Loading -> LoadingView()
                is ScreenState.Error -> ErrorView(current.message, model::load)
                is ScreenState.Content -> {
                    if (current.data.isEmpty()) Text("Избранных покемонов пока нет")
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(current.data, key = { it.pokemonId }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Sprite(app.sprites, item.pokemonId, item.name, 64)
                                    Text(item.name, Modifier.weight(1f))
                                    TextButton(onClick = { if (findNavController().currentDestination?.id == R.id.favoriteFragment) findNavController().navigate(R.id.detailFragment, bundleOf("key" to item.pokemonId.toString())) }) { Text("Детали") }
                                    TextButton(onClick = { model.remove(item) }) { Text("Удалить") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
