package com.example.pokedex.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApi {
    @GET("pokemon")
    suspend fun getList(@Query("limit") limit: Int, @Query("offset") offset: Int): PokemonPageDto

    @GET("pokemon/{idOrName}/")
    suspend fun getDetail(@Path("idOrName") idOrName: String): PokemonDto
}
