package de.patrickwire.myapplication.pokedexxml.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import de.patrickwire.myapplication.pokedexxml.R
import de.patrickwire.myapplication.pokedexxml.model.Pokemon

/**
 * RecyclerView Adapter for displaying Pokemon list
 * This demonstrates the traditional ViewHolder pattern with XML layouts
 */
class PokemonAdapter(
    private val pokemonList: List<Pokemon>,
    private val onPokemonClick: (Pokemon) -> Unit
) : RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    /**
     * ViewHolder class that holds references to the views in item_pokemon.xml
     * This is the traditional approach for RecyclerView
     */
    class PokemonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val pokemonImageView: ImageView = itemView.findViewById(R.id.pokemonImageView)
        val pokemonNameTextView: TextView = itemView.findViewById(R.id.pokemonNameTextView)
        val pokemonIdTextView: TextView = itemView.findViewById(R.id.pokemonIdTextView)
    }

    /**
     * Create new ViewHolder by inflating the item_pokemon.xml layout
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pokemon, parent, false)
        return PokemonViewHolder(view)
    }

    /**
     * Bind data to the ViewHolder
     */
    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = pokemonList[position]

        // Set Pokemon name (capitalize first letter)
        holder.pokemonNameTextView.text = pokemon.name.replaceFirstChar { it.uppercase() }

        // Set Pokemon ID with leading zeros
        holder.pokemonIdTextView.text = "#${pokemon.id.toString().padStart(3, '0')}"

        // Load Pokemon image using Glide
        pokemon.sprites.front_default?.let { imageUrl ->
            Log.d("PokemonAdapter", "Loading image for ${pokemon.name}: $imageUrl")
            Glide.with(holder.itemView.context)
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.pokemon_placeholder)
                .error(R.drawable.pokemon_placeholder)
                .into(holder.pokemonImageView)
        } ?: run {
            Log.w("PokemonAdapter", "No image URL for ${pokemon.name}")
            holder.pokemonImageView.setImageResource(R.drawable.pokemon_placeholder)
        }

        // Set click listener for the entire item
        holder.itemView.setOnClickListener {
            onPokemonClick(pokemon)
        }
    }

    /**
     * Return the total number of items
     */
    override fun getItemCount(): Int = pokemonList.size
}
