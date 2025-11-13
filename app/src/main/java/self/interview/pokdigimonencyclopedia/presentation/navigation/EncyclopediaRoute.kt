package self.interview.pokdigimonencyclopedia.presentation.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class EncyclopediaRoute(val route: String) {
    data object List : EncyclopediaRoute("creatureList")

    data object Detail : EncyclopediaRoute("creatureDetail/{creatureId}") {
        const val creatureIdArg = "creatureId"
        val navArguments = listOf(
            navArgument(creatureIdArg) { type = NavType.StringType }
        )

        fun create(creatureId: String): String = "creatureDetail/$creatureId"
    }
}

