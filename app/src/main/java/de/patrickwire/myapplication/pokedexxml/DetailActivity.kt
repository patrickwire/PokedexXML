package de.patrickwire.myapplication.pokedexxml

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import de.patrickwire.myapplication.pokedexxml.model.Pokemon

/**
 * Detail Activity showing detailed information about a selected Pokemon
 * This demonstrates the traditional Activity approach with XML layouts and findViewById
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var pokemonNameTextView: TextView
    private lateinit var pokemonIdTextView: TextView
    private lateinit var pokemonImageView: ImageView
    private lateinit var pokemonTypesTextView: TextView
    private lateinit var pokemonHeightTextView: TextView
    private lateinit var pokemonWeightTextView: TextView
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Initialize views using findViewById (traditional approach)
        pokemonNameTextView = findViewById(R.id.pokemonNameTextView)
        pokemonIdTextView = findViewById(R.id.pokemonIdTextView)
        pokemonImageView = findViewById(R.id.pokemonImageView)
        pokemonTypesTextView = findViewById(R.id.pokemonTypesTextView)
        pokemonHeightTextView = findViewById(R.id.pokemonHeightTextView)
        pokemonWeightTextView = findViewById(R.id.pokemonWeightTextView)
        backButton = findViewById(R.id.backButton)

        // Get Pokemon data from Intent
        @Suppress("DEPRECATION")
        val pokemon = intent.getSerializableExtra("pokemon") as? Pokemon

        if (pokemon != null) {
            displayPokemonDetails(pokemon)
        } else {
            // If no Pokemon data, go back
            finish()
        }

        // Set up back button
        backButton.setOnClickListener {
            finish()
        }
    }

    /**
     * Display Pokemon details in the views
     */
    private fun displayPokemonDetails(pokemon: Pokemon) {
        // Set Pokemon name (capitalize first letter)
        pokemonNameTextView.text = pokemon.name.replaceFirstChar { it.uppercase() }

        // Set Pokemon ID with leading zeros
        pokemonIdTextView.text = "#${pokemon.id.toString().padStart(3, '0')}"

        // Load Pokemon image using Glide
        pokemon.sprites.front_default?.let { imageUrl ->
            Log.d("DetailActivity", "Loading image for ${pokemon.name}: $imageUrl")
            Glide.with(this)
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.pokemon_placeholder)
                .error(R.drawable.pokemon_placeholder)
                .into(pokemonImageView)
        } ?: run {
            Log.w("DetailActivity", "No image URL for ${pokemon.name}")
            pokemonImageView.setImageResource(R.drawable.pokemon_placeholder)
        }

        // Set Pokemon types
        val types = pokemon.types.joinToString(", ") { typeSlot ->
            typeSlot.type.name.replaceFirstChar { it.uppercase() }
        }
        pokemonTypesTextView.text = types

        // Set height (API returns in decimeters)
        val heightInMeters = pokemon.height / 10.0
        pokemonHeightTextView.text = String.format("%.1f m", heightInMeters)

        // Set weight (API returns in hectograms)
        val weightInKg = pokemon.weight / 10.0
        pokemonWeightTextView.text = String.format("%.1f kg", weightInKg)
    }
}
