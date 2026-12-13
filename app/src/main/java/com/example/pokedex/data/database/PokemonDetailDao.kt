package com.example.pokedex.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query

@Dao
interface PokemonDetailDao {
    @Query("SELECT * FROM pokemon_details WHERE id = :id")
    suspend fun getById(id: Int): PokemonDetailEntity?

    @Query("SELECT * FROM pokemon_details WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PokemonDetailEntity)
}
