package com.example.pokedex.ui.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

class ListFragment : ComposeFragment() {
    private val model: ListViewModel by viewModels { viewModelFactory { initializer { ListViewModel(app.repository) } } }

    private fun open(key: String) {
        if (findNavController().currentDestination?.id == R.id.listFragment)
            findNavController().navigate(R.id.detailFragment, bundleOf("key" to key))
    }

    @Composable
    override fun Content() {
        val state by model.state.collectAsStateWithLifecycle()
        val offset by model.offset.collectAsStateWithLifecycle()
        val query by model.query.collectAsStateWithLifecycle()
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Покедекс", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { if (findNavController().currentDestination?.id == R.id.listFragment) findNavController().navigate(R.id.favoriteFragment) }) { Text("Избранное") }
            OutlinedTextField(value = query, onValueChange = model::setQuery, label = { Text("Имя покемона (например, pikachu)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(onClick = { open(query.trim().lowercase()) }, enabled = query.isNotBlank()) { Text("Найти") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = model::previous, enabled = offset > 0 && state !is ScreenState.Loading) { Text("Назад") }
                OutlinedButton(onClick = model::refresh, enabled = state !is ScreenState.Loading) { Text("Обновить") }
            }
            Text("Страница ${offset / 20 + 1}")
            when (val current = state) {
                ScreenState.Loading -> Box(Modifier.weight(1f)) { LoadingView() }
                is ScreenState.Error -> ErrorView(current.message, model::retry)
                is ScreenState.Content -> {
                    if (current.data.isEmpty()) Text("Покемонов на странице нет")
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(current.data, key = { it.name }) { pokemon ->
                            Card(onClick = { open(pokemon.name) }, modifier = Modifier.fillMaxWidth()) {
                                Text(pokemon.name, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    Button(onClick = model::next, enabled = current.data.size == 20, modifier = Modifier.fillMaxWidth()) { Text("Следующая страница") }
                }
            }
        }
    }
}
