package com.example.pokedex.ui

import java.io.IOException
import retrofit2.HttpException

sealed interface ScreenState<out T> {
    data object Loading : ScreenState<Nothing>
    data class Content<T>(val data: T) : ScreenState<T>
    data class Error(val message: String) : ScreenState<Nothing>
}

fun errorMessage(e: Exception): String = when (e) {
    is HttpException -> if (e.code() == 404) "Покемон не найден" else "Ошибка сервера: ${e.code()}"
    is IOException -> "Нет соединения с сервером. Проверьте интернет."
    else -> "Не удалось загрузить данные: ${e.localizedMessage.orEmpty()}"
}
