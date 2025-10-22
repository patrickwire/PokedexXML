package de.patrickwire.myapplication.pokedexcompose.model

import java.io.Serializable

/**
 * Simple Pokemon data class representing a Pokemon from PokeAPI
 */
data class Pokemon(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: Sprites,
    val types: List<TypeSlot>
) : Serializable

data class Sprites(
    val front_default: String?
) : Serializable

data class TypeSlot(
    val type: Type
) : Serializable

data class Type(
    val name: String
) : Serializable

/**
 * Response for the Pokemon list endpoint
 */
data class PokemonListResponse(
    val results: List<PokemonListItem>
)

data class PokemonListItem(
    val name: String,
    val url: String
)
