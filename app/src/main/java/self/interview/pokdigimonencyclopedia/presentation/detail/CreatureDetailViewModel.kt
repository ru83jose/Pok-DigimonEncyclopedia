package self.interview.pokdigimonencyclopedia.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import self.interview.pokdigimonencyclopedia.domain.source.CreatureSourceController
import self.interview.pokdigimonencyclopedia.domain.usecase.GetCreatureDetailUseCase
import self.interview.pokdigimonencyclopedia.presentation.navigation.EncyclopediaRoute

@HiltViewModel
class CreatureDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCreatureDetail: GetCreatureDetailUseCase,
    private val sourceController: CreatureSourceController
) : ViewModel() {

    private val creatureId: String =
        savedStateHandle.get<String>(EncyclopediaRoute.Detail.creatureIdArg)
            ?: error("Missing creatureId navigation argument")

    private val mutableState = MutableStateFlow(CreatureDetailState(source = sourceController.current))
    val state: StateFlow<CreatureDetailState> = mutableState

    init {
        observeSourceChanges()
        loadDetail()
    }

    fun onIntent(intent: CreatureDetailIntent) {
        when (intent) {
            CreatureDetailIntent.Retry -> loadDetail()
            CreatureDetailIntent.ClearError -> mutableState.update { it.copy(errorMessage = null) }
        }
    }

    private fun loadDetail() {
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getCreatureDetail(creatureId) }
                .onSuccess { detail ->
                    mutableState.update { it.copy(isLoading = false, creature = detail, errorMessage = null) }
                }
                .onFailure { throwable ->
                    mutableState.update {
                        it.copy(
                            isLoading = false,
                            creature = null,
                            errorMessage = throwable.message ?: "讀取詳細資料失敗"
                        )
                    }
                }
        }
    }

    private fun observeSourceChanges() {
        viewModelScope.launch {
            sourceController.source.drop(1).collect { newSource ->
                mutableState.update { current ->
                    current.copy(source = newSource, errorMessage = null)
                }
            }
        }
    }
}

