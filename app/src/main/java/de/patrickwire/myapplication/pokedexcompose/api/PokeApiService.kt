package de.patrickwire.myapplication.pokedexcompose.api

import de.patrickwire.myapplication.pokedexcompose.model.Pokemon
import de.patrickwire.myapplication.pokedexcompose.model.PokemonListResponse
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for PokeAPI endpoints
 */
interface PokeApiService {

    /**
     * Get a list of Pokemon
     * @param limit Number of Pokemon to fetch
     * @param offset Starting position
     */
    @GET("pokemon")
    fun getPokemonList(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Call<PokemonListResponse>

    /**
     * Get detailed information about a specific Pokemon
     * @param id Pokemon ID or name
     */
    @GET("pokemon/{id}")
    fun getPokemon(@Path("id") id: String): Call<Pokemon>

    companion object {
        private const val BASE_URL = "https://pokeapi.co/api/v2/"

        /**
         * Create and configure the Retrofit service
         */
        fun create(): PokeApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return retrofit.create(PokeApiService::class.java)
        }
    }
}
