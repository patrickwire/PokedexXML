package de.patrickwire.myapplication.pokedexxml

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import de.patrickwire.myapplication.pokedexxml.adapter.PokemonAdapter
import de.patrickwire.myapplication.pokedexxml.model.Pokemon
import de.patrickwire.myapplication.pokedexxml.model.Sprites
import de.patrickwire.myapplication.pokedexxml.model.Type
import de.patrickwire.myapplication.pokedexxml.model.TypeSlot

/**
 * Test version of MainActivity with hardcoded Pokemon data
 * Use this to verify the RecyclerView and UI are working correctly
 *
 * To use: In AndroidManifest.xml, temporarily change .MainActivity to .MainActivityTest
 */
class MainActivityTest : AppCompatActivity() {

    private lateinit var pokemonRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        pokemonRecyclerView = findViewById(R.id.pokemonRecyclerView)
        progressBar = findViewById(R.id.progressBar)

        // Set up RecyclerView
        pokemonRecyclerView.layoutManager = LinearLayoutManager(this)

        // Hide progress bar
        progressBar.visibility = android.view.View.GONE
        pokemonRecyclerView.visibility = android.view.View.VISIBLE

        // Create test Pokemon data
        val testPokemonList = createTestPokemon()

        // Set adapter with test data
        val adapter = PokemonAdapter(testPokemonList) { pokemon ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("pokemon", pokemon)
            startActivity(intent)
        }

        pokemonRecyclerView.adapter = adapter
    }

    /**
     * Create test Pokemon data to verify UI is working
     * Shows 20 popular Pokemon as a representative sample
     */
    private fun createTestPokemon(): List<Pokemon> {
        return listOf(
            Pokemon(1, "bulbasaur", 7, 69, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png"), listOf(TypeSlot(Type("grass")))),
            Pokemon(4, "charmander", 6, 85, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png"), listOf(TypeSlot(Type("fire")))),
            Pokemon(7, "squirtle", 5, 90, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/7.png"), listOf(TypeSlot(Type("water")))),
            Pokemon(10, "caterpie", 3, 29, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/10.png"), listOf(TypeSlot(Type("bug")))),
            Pokemon(16, "pidgey", 3, 18, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/16.png"), listOf(TypeSlot(Type("flying")))),
            Pokemon(19, "rattata", 3, 35, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/19.png"), listOf(TypeSlot(Type("normal")))),
            Pokemon(25, "pikachu", 4, 60, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png"), listOf(TypeSlot(Type("electric")))),
            Pokemon(35, "clefairy", 6, 75, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/35.png"), listOf(TypeSlot(Type("fairy")))),
            Pokemon(39, "jigglypuff", 5, 55, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/39.png"), listOf(TypeSlot(Type("fairy")))),
            Pokemon(50, "diglett", 2, 8, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/50.png"), listOf(TypeSlot(Type("ground")))),
            Pokemon(54, "psyduck", 8, 196, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/54.png"), listOf(TypeSlot(Type("water")))),
            Pokemon(66, "machop", 8, 195, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/66.png"), listOf(TypeSlot(Type("fighting")))),
            Pokemon(74, "geodude", 4, 200, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/74.png"), listOf(TypeSlot(Type("rock")))),
            Pokemon(94, "gengar", 15, 405, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/94.png"), listOf(TypeSlot(Type("ghost")))),
            Pokemon(104, "cubone", 4, 65, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/104.png"), listOf(TypeSlot(Type("ground")))),
            Pokemon(113, "chansey", 11, 346, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/113.png"), listOf(TypeSlot(Type("normal")))),
            Pokemon(131, "lapras", 25, 2200, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/131.png"), listOf(TypeSlot(Type("water")))),
            Pokemon(133, "eevee", 3, 65, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/133.png"), listOf(TypeSlot(Type("normal")))),
            Pokemon(143, "snorlax", 21, 4600, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png"), listOf(TypeSlot(Type("normal")))),
            Pokemon(150, "mewtwo", 20, 1220, Sprites("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/150.png"), listOf(TypeSlot(Type("psychic"))))
        )
    }
}
