package com.example.pokdex.data

import android.content.Context
import com.example.pokdex.api.PokemonApi
import com.example.pokdex.api.providePokemonApi
import com.example.pokdex.model.PokemonDetail
import com.example.pokdex.model.PokemonSummary
import com.example.pokdex.model.toDomain
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// --- D1: The Contract ---------------------------------------------------

interface PokemonRepository {
    fun observePokemon(): Flow<List<PokemonSummary>>
    suspend fun refreshList()
    suspend fun getDetail(name: String): PokemonDetail
}

// --- D2: Real Repository (Offline-first) --------------------------------

class RealPokemonRepository(
    private val api: PokemonApi,
    private val dao: PokemonDao
) : PokemonRepository {

    override fun observePokemon(): Flow<List<PokemonSummary>> {
        return dao.observeAll().map { entities ->
            entities.map { PokemonSummary(it.dexNumber, it.name) }
        }
    }

    override suspend fun refreshList() {
        // Fetch 151 pokemon (Gen 1)
        val response = api.getPokemonList(limit = 151, offset = 0)
        val entities = response.results.map { dto ->
            val summary = dto.toDomain()
            CachedPokemon(name = summary.name, dexNumber = summary.dexNumber)
        }
        dao.upsertAll(entities)
    }

    override suspend fun getDetail(name: String): PokemonDetail {
        val cached = dao.getPokemonByName(name)
        if (cached?.heightMeters != null) {
            return PokemonDetail(
                dexNumber = cached.dexNumber,
                name = cached.name,
                heightMeters = cached.heightMeters,
                weightKg = cached.weightKg ?: 0.0,
                types = cached.types?.split(",") ?: emptyList()
            )
        }

        val dto = api.getPokemonDetail(name)
        val detail = dto.toDomain()
        
        dao.upsert(
            CachedPokemon(
                name = detail.name,
                dexNumber = detail.dexNumber,
                heightMeters = detail.heightMeters,
                weightKg = detail.weightKg,
                types = detail.types.joinToString(",")
            )
        )
        
        return detail
    }
}

// --- D3: Fake Repository (For Tests & Demo) -----------------------------

class FakePokemonRepository : PokemonRepository {
    private val fakes = listOf(
        PokemonSummary(1, "bulbasaur"),
        PokemonSummary(4, "charmander"),
        PokemonSummary(7, "squirtle"),
        PokemonSummary(25, "pikachu")
    )

    override fun observePokemon(): Flow<List<PokemonSummary>> = flowOf(fakes)

    override suspend fun refreshList() {
        delay(1000)
    }

    override suspend fun getDetail(name: String): PokemonDetail {
        delay(1000)
        return when (name.lowercase()) {
            "bulbasaur" -> PokemonDetail(1, "bulbasaur", 0.7, 6.9, listOf("🌿", "☠️"))
            "pikachu" -> PokemonDetail(25, "pikachu", 0.4, 6.0, listOf("⚡"))
            else -> PokemonDetail(0, name, 0.0, 0.0, emptyList())
        }
    }
}

fun providePokemonRepository(context: Context, useFake: Boolean = false): PokemonRepository {
    return if (useFake) {
        FakePokemonRepository()
    } else {
        RealPokemonRepository(
            api = providePokemonApi(),
            dao = PokemonDatabase.getInstance(context).pokemonDao()
        )
    }
}
