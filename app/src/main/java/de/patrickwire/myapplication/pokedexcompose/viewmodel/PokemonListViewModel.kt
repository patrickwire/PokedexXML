package de.patrickwire.myapplication.pokedexcompose.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.patrickwire.myapplication.pokedexcompose.api.PokeApiService
import de.patrickwire.myapplication.pokedexcompose.model.Pokemon
import de.patrickwire.myapplication.pokedexcompose.model.PokemonListResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * ViewModel for the Pokemon list screen
 */
class PokemonListViewModel : ViewModel() {

    private val apiService = PokeApiService.create()

    private val _uiState = MutableStateFlow<PokemonListUiState>(PokemonListUiState.Loading)
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "PokemonListViewModel"
    }

    init {
        loadPokemon()
    }

    /**
     * Load Pokemon from PokeAPI
     */
    private fun loadPokemon() {
        _uiState.value = PokemonListUiState.Loading

        Log.d(TAG, "Starting to load Pokemon from API...")

        // Fetch Pokemon list from API - First 150 (Generation 1)
        apiService.getPokemonList(limit = 150, offset = 0).enqueue(object : Callback<PokemonListResponse> {
            override fun onResponse(
                call: Call<PokemonListResponse>,
                response: Response<PokemonListResponse>
            ) {
                Log.d(TAG, "Received response: ${response.code()}")
                if (response.isSuccessful && response.body() != null) {
                    val pokemonListResponse = response.body()!!
                    Log.d(TAG, "Pokemon list received: ${pokemonListResponse.results.size} Pokemon")
                    fetchPokemonDetails(pokemonListResponse.results.map { it.name })
                } else {
                    Log.e(TAG, "Failed to load Pokemon list: ${response.code()}")
                    _uiState.value = PokemonListUiState.Error("Failed to load Pokemon list: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<PokemonListResponse>, t: Throwable) {
                Log.e(TAG, "Network error: ${t.message}", t)
                _uiState.value = PokemonListUiState.Error("Network error: ${t.message}")
            }
        })
    }

    /**
     * Fetch detailed information for each Pokemon
     */
    private fun fetchPokemonDetails(pokemonNames: List<String>) {
        if (pokemonNames.isEmpty()) {
            Log.e(TAG, "No Pokemon names to fetch!")
            _uiState.value = PokemonListUiState.Error("No Pokemon in list")
            return
        }

        viewModelScope.launch {
            val pokemonList = mutableListOf<Pokemon>()
            var loadedCount = 0
            val totalCount = pokemonNames.size

            Log.d(TAG, "Fetching details for $totalCount Pokemon")

            pokemonNames.forEach { name ->
                apiService.getPokemon(name).enqueue(object : Callback<Pokemon> {
                    override fun onResponse(call: Call<Pokemon>, response: Response<Pokemon>) {
                        synchronized(this@PokemonListViewModel) {
                            if (response.isSuccessful && response.body() != null) {
                                val pokemon = response.body()!!
                                pokemonList.add(pokemon)
                                Log.d(TAG, "Loaded Pokemon: ${pokemon.name} (${pokemon.id})")
                            } else {
                                Log.e(TAG, "Failed to load Pokemon: $name - ${response.code()}")
                            }

                            loadedCount++
                            Log.d(TAG, "Progress: $loadedCount/$totalCount")

                            if (loadedCount == totalCount) {
                                // All Pokemon loaded, sort by ID and display
                                val sortedList = pokemonList.sortedBy { it.id }
                                Log.d(TAG, "All Pokemon loaded: ${sortedList.size} total")
                                _uiState.value = PokemonListUiState.Success(sortedList)
                            }
                        }
                    }

                    override fun onFailure(call: Call<Pokemon>, t: Throwable) {
                        synchronized(this@PokemonListViewModel) {
                            Log.e(TAG, "Failed to load Pokemon: $name - ${t.message}", t)
                            loadedCount++
                            Log.d(TAG, "Progress (with error): $loadedCount/$totalCount")

                            if (loadedCount == totalCount) {
                                val sortedList = pokemonList.sortedBy { it.id }
                                if (sortedList.isEmpty()) {
                                    _uiState.value = PokemonListUiState.Error("Failed to load Pokemon")
                                } else {
                                    _uiState.value = PokemonListUiState.Success(sortedList)
                                }
                            }
                        }
                    }
                })
            }
        }
    }

    fun retry() {
        loadPokemon()
    }
}

/**
 * UI state for Pokemon list screen
 */
sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(val pokemonList: List<Pokemon>) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
}
