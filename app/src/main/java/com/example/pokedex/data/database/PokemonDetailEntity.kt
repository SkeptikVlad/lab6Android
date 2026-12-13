package com.example.pokedex.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "pokemon_details")
data class PokemonDetailEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val spriteUrl: String,
    val types: String,
    val statsJson: String,
    val height: Int,
    val weight: Int,
    val cachedAt: Long
)
