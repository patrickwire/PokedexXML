package de.patrickwire.myapplication.pokedexcompose.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.gson.Gson
import de.patrickwire.myapplication.pokedexcompose.model.Pokemon
import de.patrickwire.myapplication.pokedexcompose.ui.screen.PokemonDetailScreen
import de.patrickwire.myapplication.pokedexcompose.ui.screen.PokemonListScreen
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Navigation routes
 */
sealed class Screen(val route: String) {
    object PokemonList : Screen("pokemon_list")
    object PokemonDetail : Screen("pokemon_detail/{pokemon}") {
        fun createRoute(pokemon: Pokemon): String {
            val json = Gson().toJson(pokemon)
            val encodedJson = URLEncoder.encode(json, "UTF-8")
            return "pokemon_detail/$encodedJson"
        }
    }
}

/**
 * Main navigation component
 */
@Composable
fun PokedexNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.PokemonList.route
    ) {
        composable(Screen.PokemonList.route) {
            PokemonListScreen(
                onPokemonClick = { pokemon ->
                    val route = Screen.PokemonDetail.createRoute(pokemon)
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.PokemonDetail.route) { backStackEntry ->
            val encodedJson = backStackEntry.arguments?.getString("pokemon")
            val json = URLDecoder.decode(encodedJson, "UTF-8")
            val pokemon = Gson().fromJson(json, Pokemon::class.java)

            PokemonDetailScreen(
                pokemon = pokemon,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
