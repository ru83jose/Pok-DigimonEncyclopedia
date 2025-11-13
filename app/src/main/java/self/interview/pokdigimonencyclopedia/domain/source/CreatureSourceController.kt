package self.interview.pokdigimonencyclopedia.domain.source

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource

class CreatureSourceController(
    initialSource: CreatureSource
) {

    private val mutableSource = MutableStateFlow(initialSource)
    val source: StateFlow<CreatureSource> = mutableSource

    val current: CreatureSource
        get() = mutableSource.value

    fun setSource(newSource: CreatureSource) {
        if (newSource == mutableSource.value) return
        mutableSource.value = newSource
    }

    fun toggle() {
        mutableSource.update { previous ->
            when (previous) {
                CreatureSource.POKEMON -> CreatureSource.DIGIMON
                CreatureSource.DIGIMON -> CreatureSource.POKEMON
            }
        }
    }
}


