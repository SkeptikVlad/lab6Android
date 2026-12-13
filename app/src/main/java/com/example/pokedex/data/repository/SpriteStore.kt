package com.example.pokedex.data.repository

import android.content.Context
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

// Сохраняем сами байты изображения, а не только URL. Избранное работает без сети.
class SpriteStore(context: Context, private val client: OkHttpClient) {
    private val folder = File(context.filesDir, "sprites")
    fun file(id: Int): File = File(folder, "$id.png")

    suspend fun cache(id: Int, url: String) = withContext(Dispatchers.IO) {
        if (url.isBlank() || file(id).exists()) return@withContext
        folder.mkdirs()
        val target = file(id)
        val temp = File.createTempFile("sprite-", ".tmp", folder)
        try {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Sprite HTTP ${response.code}")
                val body = response.body ?: throw IOException("Пустое изображение")
                temp.outputStream().use { out -> body.byteStream().use { it.copyTo(out) } }
                if (!temp.renameTo(target) && !target.exists()) throw IOException("Не сохранён спрайт")
            }
        } finally { temp.delete() }
    }
}
