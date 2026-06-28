package com.example.pokdex.model

import kotlinx.serialization.Serializable

// --- B1: DTOs -----------------------------------------------------------

@Serializable
data class PokemonListResponse(
    val results: List<PokemonSummaryDto>
)

@Serializable
data class PokemonSummaryDto(
    val name: String,
    val url: String
)

@Serializable
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<PokemonTypeSlotDto>
)

@Serializable
data class PokemonTypeSlotDto(
    val type: PokemonTypeDto
)

@Serializable
data class PokemonTypeDto(
    val name: String
)

// --- B3: Domain Models --------------------------------------------------

data class PokemonSummary(
    val dexNumber: Int,
    val name: String
)

data class PokemonDetail(
    val dexNumber: Int,
    val name: String,
    val heightMeters: Double,
    val weightKg: Double,
    val types: List<String>
)

// --- B4: Mapper ---------------------------------------------------------

fun PokemonSummaryDto.toDomain(): PokemonSummary {
    // Extract dex number from URL (e.g. https://pokeapi.co/api/v2/pokemon/25/)
    val dexNumber = url.trimEnd('/').split('/').last().toIntOrNull() ?: 0
    return PokemonSummary(dexNumber, name)
}

fun PokemonDetailDto.toDomain(): PokemonDetail {
    return PokemonDetail(
        dexNumber = id,
        name = name,
        heightMeters = height / 10.0,
        weightKg = weight / 10.0,
        types = types.map { it.type.name.toTypeEmoji() }
    )
}

private fun String.toTypeEmoji(): String {
    return when (this.lowercase()) {
        "grass" -> "🌿"
        "fire" -> "🔥"
        "water" -> "💧"
        "electric" -> "⚡"
        "poison" -> "☠️"
        "bug" -> "🐞"
        "flying" -> "🦅"
        "normal" -> "🔘"
        "ground" -> "⛰️"
        "fairy" -> "🧚"
        "fighting" -> "🥊"
        "psychic" -> "🧠"
        "rock" -> "🪨"
        "steel" -> "⚙️"
        "ice" -> "🧊"
        "ghost" -> "👻"
        "dragon" -> "🐉"
        "dark" -> "🌑"
        else -> this
    }
}
