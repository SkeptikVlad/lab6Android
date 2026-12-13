package com.example.pokedex.data.repository

import com.example.pokedex.data.database.*
import com.example.pokedex.data.network.PokemonApi
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class PokemonRepository(
    database: AppDatabase,
    private val api: PokemonApi,
    private val sprites: SpriteStore
) {
    private val listDao = database.pokemonListDao()
    private val detailDao = database.pokemonDetailDao()
    private val favoriteDao = database.favoriteDao()
    private val favoriteLock = Mutex()
    private val gson = Gson()

    fun observeListPage(offset: Int) = listDao.observePage(offset)

    // Cache-first: каждая страница хранится отдельно по offset.
    suspend fun getListPage(offset: Int, refresh: Boolean = false): List<PokemonListEntity> {
        if (!refresh && listDao.hasPage(offset)) return listDao.observePage(offset).first()
        try {
            val response = api.getList(20, offset)
            val rows = response.results.map { PokemonListEntity(it.name, it.url, offset) }
            listDao.insert(rows)
            return listDao.observePage(offset).first()
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            val cached = listDao.observePage(offset).first()
            if (cached.isNotEmpty()) return cached
            throw e
        }
    }

    // Network-first: новые данные записываются в Room, при ошибке читаем кеш.
    suspend fun getDetail(key: String): PokemonDetailEntity {
        val result = try {
            val dto = api.getDetail(key)
            PokemonDetailEntity(dto.id, dto.name, dto.sprites.frontDefault.orEmpty(),
                dto.types.joinToString(", ") { it.type.name }, gson.toJson(dto.stats),
                dto.height, dto.weight, System.currentTimeMillis()).also { detailDao.insert(it) }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (e is HttpException && e.code() == 404) throw e
            val cached = key.toIntOrNull()?.let { detailDao.getById(it) } ?: detailDao.getByName(key)
            cached ?: throw e
        }
        try { sprites.cache(result.id, result.spriteUrl) }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { /* Карточка доступна даже если спрайт не загрузился. */ }
        return result
    }

    fun observeFavorites() = favoriteDao.observeFavorites()
    fun isFavorite(id: Int) = favoriteDao.isFavorite(id)
    suspend fun getFavorite(id: Int) = favoriteDao.getById(id)

    suspend fun toggleFavorite(pokemon: PokemonDetailEntity) = favoriteLock.withLock {
        val existing = favoriteDao.getById(pokemon.id)
        if (existing != null) favoriteDao.delete(existing)
        else favoriteDao.insert(FavoriteEntity(pokemon.id, pokemon.name, pokemon.spriteUrl, System.currentTimeMillis()))
    }
    suspend fun removeFavorite(item: FavoriteEntity) = favoriteLock.withLock { favoriteDao.delete(item) }
}
