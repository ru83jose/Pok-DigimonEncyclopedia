package self.interview.pokdigimonencyclopedia.presentation.list

import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSummary

data class CreatureListState(
    val source: CreatureSource,
    val items: List<CreatureSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPaginating: Boolean = false,
    val isSearchInProgress: Boolean = false,
    val totalCount: Int = 0,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val pendingScrollItemId: String? = null
) {
    val title: String = when (source) {
        CreatureSource.POKEMON -> CreatureSource.POKEMON.value
        CreatureSource.DIGIMON -> CreatureSource.DIGIMON.value
    }
}

sealed interface CreatureListIntent {
    data object LoadInitial : CreatureListIntent
    data object LoadNextPage : CreatureListIntent
    data object Refresh : CreatureListIntent
    data object ClearError : CreatureListIntent
    data object ToggleSource : CreatureListIntent
    data class UpdateSearchQuery(val value: String) : CreatureListIntent
    data class SearchFromNumber(val value: String) : CreatureListIntent
    data object ClearScrollTarget : CreatureListIntent
}

