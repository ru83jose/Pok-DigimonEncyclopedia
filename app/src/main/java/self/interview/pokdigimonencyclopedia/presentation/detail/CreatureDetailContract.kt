package self.interview.pokdigimonencyclopedia.presentation.detail

import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource

data class CreatureDetailState(
    val source: CreatureSource,
    val isLoading: Boolean = true,
    val creature: CreatureDetail? = null,
    val errorMessage: String? = null
) {
    val title: String = creature?.displayName ?: when (source) {
        CreatureSource.POKEMON -> CreatureSource.POKEMON.value
        CreatureSource.DIGIMON -> CreatureSource.DIGIMON.value
    }
}

sealed interface CreatureDetailIntent {
    data object Retry : CreatureDetailIntent
    data object ClearError : CreatureDetailIntent
}

