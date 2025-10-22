package de.patrickwire.myapplication.pokedexcompose.viewmodel

import androidx.lifecycle.ViewModel
import de.patrickwire.myapplication.pokedexcompose.model.Pokemon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Pokemon detail screen
 */
class PokemonDetailViewModel : ViewModel() {

    private val _pokemon = MutableStateFlow<Pokemon?>(null)
    val pokemon: StateFlow<Pokemon?> = _pokemon.asStateFlow()

    fun setPokemon(pokemon: Pokemon) {
        _pokemon.value = pokemon
    }
}
