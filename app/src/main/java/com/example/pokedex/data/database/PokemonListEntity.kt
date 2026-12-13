package com.example.pokedex.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "pokemon_list")
data class PokemonListEntity(
    @PrimaryKey val name: String,
    val url: String,
    val pageOffset: Int
)
