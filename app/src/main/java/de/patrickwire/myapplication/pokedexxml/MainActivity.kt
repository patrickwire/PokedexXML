package de.patrickwire.myapplication.pokedexxml

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import de.patrickwire.myapplication.pokedexxml.adapter.PokemonAdapter
import de.patrickwire.myapplication.pokedexxml.api.PokeApiService
import de.patrickwire.myapplication.pokedexxml.model.Pokemon
import de.patrickwire.myapplication.pokedexxml.model.PokemonListResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Main Activity showing the list of Pokemon
 * This demonstrates the traditional Activity approach with XML layouts and findViewById
 */
class MainActivity : AppCompatActivity() {

    private lateinit var pokemonRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var apiService: PokeApiService
    private val pokemonList = mutableListOf<Pokemon>()

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views using findViewById (traditional approach)
        pokemonRecyclerView = findViewById(R.id.pokemonRecyclerView)
        progressBar = findViewById(R.id.progressBar)

        // Set up RecyclerView with LinearLayoutManager
        pokemonRecyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize API service
        apiService = PokeApiService.create()

        // Load Pokemon data
        loadPokemon()
    }

    /**
     * Load Pokemon from PokeAPI
     */
    private fun loadPokemon() {
        // Show loading indicator
        progressBar.visibility = View.VISIBLE
        pokemonRecyclerView.visibility = View.GONE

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
                    // Fetch detailed info for each Pokemon
                    fetchPokemonDetails(pokemonListResponse.results.map { it.name })
                } else {
                    Log.e(TAG, "Failed to load Pokemon list: ${response.code()}")
                    showError("Failed to load Pokemon list: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<PokemonListResponse>, t: Throwable) {
                Log.e(TAG, "Network error: ${t.message}", t)
                showError("Network error: ${t.message}")
            }
        })
    }

    /**
     * Fetch detailed information for each Pokemon
     */
    private fun fetchPokemonDetails(pokemonNames: List<String>) {
        if (pokemonNames.isEmpty()) {
            Log.e(TAG, "No Pokemon names to fetch!")
            showError("No Pokemon in list")
            return
        }

        var loadedCount = 0
        val totalCount = pokemonNames.size

        Log.d(TAG, "Fetching details for $totalCount Pokemon")

        pokemonNames.forEach { name ->
            apiService.getPokemon(name).enqueue(object : Callback<Pokemon> {
                override fun onResponse(call: Call<Pokemon>, response: Response<Pokemon>) {
                    synchronized(this@MainActivity) {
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
                            pokemonList.sortBy { it.id }
                            Log.d(TAG, "All Pokemon loaded: ${pokemonList.size} total")

                            // Ensure UI update happens on main thread
                            runOnUiThread {
                                displayPokemon()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<Pokemon>, t: Throwable) {
                    synchronized(this@MainActivity) {
                        Log.e(TAG, "Failed to load Pokemon: $name - ${t.message}", t)
                        loadedCount++
                        Log.d(TAG, "Progress (with error): $loadedCount/$totalCount")

                        if (loadedCount == totalCount) {
                            runOnUiThread {
                                displayPokemon()
                            }
                        }
                    }
                }
            })
        }
    }

    /**
     * Display Pokemon in RecyclerView
     */
    private fun displayPokemon() {
        progressBar.visibility = View.GONE
        pokemonRecyclerView.visibility = View.VISIBLE

        Log.d(TAG, "Displaying ${pokemonList.size} Pokemon in RecyclerView")

        if (pokemonList.isEmpty()) {
            val message = "No Pokemon loaded"
            Log.e(TAG, message)
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            return
        }

        // Show success message
        Toast.makeText(this, "Loaded ${pokemonList.size} Pokemon!", Toast.LENGTH_SHORT).show()

        // Create and set adapter
        val adapter = PokemonAdapter(pokemonList) { pokemon ->
            // Handle Pokemon click - navigate to DetailActivity
            Log.d(TAG, "Pokemon clicked: ${pokemon.name}")
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("pokemon", pokemon)
            startActivity(intent)
        }

        pokemonRecyclerView.adapter = adapter
        Log.d(TAG, "Adapter set with ${pokemonList.size} items")
    }

    /**
     * Show error message
     */
    private fun showError(message: String) {
        progressBar.visibility = View.GONE
        pokemonRecyclerView.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
