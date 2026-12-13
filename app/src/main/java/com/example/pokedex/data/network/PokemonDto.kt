package com.example.pokedex.data.network

import com.google.gson.annotations.SerializedName

data class NamedResource(val name: String, val url: String)
data class PokemonPageDto(val count: Int, val next: String?, val results: List<NamedResource>)
data class PokemonSprites(@SerializedName("front_default") val frontDefault: String?)
data class PokemonType(val type: NamedResource)
data class PokemonStat(@SerializedName("base_stat") val baseStat: Int, val stat: NamedResource)
data class PokemonDto(
    val id: Int,
    val name: String,
    val sprites: PokemonSprites,
    val types: List<PokemonType>,
    val stats: List<PokemonStat>,
    val height: Int,
    val weight: Int
)
