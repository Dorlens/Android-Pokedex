package com.example.pokdex.api

import com.example.pokdex.model.PokemonDetailDto
import com.example.pokdex.model.PokemonListResponse
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// --- B2: Retrofit API ---------------------------------------------------

interface PokemonApi {
    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): PokemonListResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(
        @Path("name") name: String
    ): PokemonDetailDto
}

fun providePokemonApi(): PokemonApi {
    val json = Json { ignoreUnknownKeys = true }
    val contentType = "application/json".toMediaType()
    
    return Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(json.asConverterFactory(contentType))
        .build()
        .create(PokemonApi::class.java)
}
