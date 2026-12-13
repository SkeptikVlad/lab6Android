package com.example.pokedex.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonListDao {
    @Query("SELECT * FROM pokemon_list WHERE pageOffset = :offset ORDER BY rowid")
    fun observePage(offset: Int): Flow<List<PokemonListEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM pokemon_list WHERE pageOffset = :offset)")
    suspend fun hasPage(offset: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<PokemonListEntity>)
}
