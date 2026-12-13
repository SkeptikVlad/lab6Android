package com.example.pokedex

import android.app.Application
import com.example.pokedex.data.database.AppDatabase
import com.example.pokedex.data.network.NetworkModule
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.data.repository.SpriteStore

class PokedexApplication : Application() {
    val sprites by lazy { SpriteStore(this, NetworkModule.client) }
    val repository by lazy {
        PokemonRepository(AppDatabase.getDatabase(this), NetworkModule.api, sprites)
    }
}
