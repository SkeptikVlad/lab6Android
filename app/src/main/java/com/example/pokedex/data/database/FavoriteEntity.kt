package com.example.pokedex.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val pokemonId: Int,
    val name: String,
    val spriteUrl: String,
    val addedAt: Long
)
