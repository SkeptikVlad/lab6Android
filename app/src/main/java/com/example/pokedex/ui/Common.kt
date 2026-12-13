package com.example.pokedex.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.pokedex.data.repository.SpriteStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LoadingView() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorView(message: String, retry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(onClick = retry) { Text("Повторить") }
    }
}

@Composable
fun Sprite(store: SpriteStore, id: Int, name: String, size: Int, revision: Long = 0L) {
    val image by produceState<ImageBitmap?>(null, store, id, revision) {
        value = withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(store.file(id).absolutePath)?.asImageBitmap()
        }
    }
    val bitmap = image
    if (bitmap != null) Image(bitmap, contentDescription = name, modifier = Modifier.size(size.dp))
    else Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) { Text("Нет фото", style = MaterialTheme.typography.labelSmall) }
}
