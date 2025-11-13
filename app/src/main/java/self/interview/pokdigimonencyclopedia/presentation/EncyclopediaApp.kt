package self.interview.pokdigimonencyclopedia.presentation

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import self.interview.pokdigimonencyclopedia.presentation.detail.CreatureDetailScreen
import self.interview.pokdigimonencyclopedia.presentation.detail.CreatureDetailViewModel
import self.interview.pokdigimonencyclopedia.presentation.list.CreatureListScreen
import self.interview.pokdigimonencyclopedia.presentation.list.CreatureListViewModel
import self.interview.pokdigimonencyclopedia.presentation.navigation.EncyclopediaRoute

@Composable
fun EncyclopediaApp() {
    val navController = rememberNavController()
    Surface(modifier = Modifier) {
        NavHost(
            navController = navController,
            startDestination = EncyclopediaRoute.List.route
        ) {
            composable(route = EncyclopediaRoute.List.route) { backStackEntry ->
                val viewModel: CreatureListViewModel = hiltViewModel(backStackEntry)
                CreatureListScreen(
                    stateFlow = viewModel.state,
                    onIntent = viewModel::onIntent,
                    onCreatureSelected = { id ->
                        navController.navigate(EncyclopediaRoute.Detail.create(id))
                    }
                )
            }
            composable(
                route = EncyclopediaRoute.Detail.route,
                arguments = EncyclopediaRoute.Detail.navArguments
            ) { backStackEntry ->
                val viewModel: CreatureDetailViewModel = hiltViewModel(backStackEntry)
                CreatureDetailScreen(
                    stateFlow = viewModel.state,
                    onIntent = viewModel::onIntent,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

