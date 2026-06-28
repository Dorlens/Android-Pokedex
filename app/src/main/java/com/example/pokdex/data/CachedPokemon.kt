package com.example.pokdex.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon")
data class CachedPokemon(
    @PrimaryKey val name: String,
    val dexNumber: Int,
    val heightMeters: Double? = null,
    val weightKg: Double? = null,
    val types: String? = null // Comma-joined type emojis
)
