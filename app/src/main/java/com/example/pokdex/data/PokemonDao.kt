package com.example.pokdex.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Query("SELECT * FROM pokemon ORDER BY dexNumber ASC")
    fun observeAll(): Flow<List<CachedPokemon>>

    @Query("SELECT * FROM pokemon WHERE name = :name")
    suspend fun getPokemonByName(name: String): CachedPokemon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pokemon: CachedPokemon)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(pokemon: List<CachedPokemon>)
}
