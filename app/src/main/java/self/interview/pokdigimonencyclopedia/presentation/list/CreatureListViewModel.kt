package self.interview.pokdigimonencyclopedia.presentation.list

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import self.interview.pokdigimonencyclopedia.R
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage
import self.interview.pokdigimonencyclopedia.domain.source.CreatureSourceController
import self.interview.pokdigimonencyclopedia.domain.usecase.GetCreaturesPageUseCase

@HiltViewModel
class CreatureListViewModel @Inject constructor(
    private val getCreaturesPage: GetCreaturesPageUseCase,
    private val sourceController: CreatureSourceController,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val mutableState = MutableStateFlow(CreatureListState(source = sourceController.current))
    val state: StateFlow<CreatureListState> = mutableState

    private var nextPage: Int? = 0
    private var loadingJob: Job? = null
    private var pendingSearchTargetId: String? = null
    private val invalidNumberMessage: String = appContext.getString(R.string.list_search_invalid)
    private val notFoundMessage: String = appContext.getString(R.string.list_search_not_found)

    init {
        observeSourceChanges()
        onIntent(CreatureListIntent.LoadInitial)
    }

    fun onIntent(intent: CreatureListIntent) {
        when (intent) {
            CreatureListIntent.LoadInitial -> loadInitial()
            CreatureListIntent.LoadNextPage -> loadNextPage()
            CreatureListIntent.Refresh -> refresh()
            CreatureListIntent.ClearError -> mutableState.update { it.copy(errorMessage = null) }
            CreatureListIntent.ToggleSource -> sourceController.toggle()
            is CreatureListIntent.UpdateSearchQuery -> updateSearchQuery(intent.value)
            is CreatureListIntent.SearchFromNumber -> searchFromNumber(intent.value)
            CreatureListIntent.ClearScrollTarget -> clearScrollTarget()
        }
    }

    private fun loadInitial() {
        if (mutableState.value.isLoading) return
        nextPage = 0
        fetchPage(reset = true)
    }

    private fun refresh() {
        if (mutableState.value.isRefreshing) return
        nextPage = 0
        fetchPage(reset = true, refreshing = true)
    }

    private fun loadNextPage() {
        if (mutableState.value.isPaginating || mutableState.value.isLoading) return
        if (nextPage == null) return
        fetchPage(reset = false)
    }

    private fun fetchPage(reset: Boolean, refreshing: Boolean = false) {
        val page = nextPage ?: return
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            mutableState.update {
                when {
                    reset && !refreshing -> it.copy(isLoading = true, errorMessage = null)
                    refreshing -> it.copy(isRefreshing = true, errorMessage = null)
                    else -> it.copy(isPaginating = true, errorMessage = null)
                }
            }
            if (reset) {
                mutableState.update { it.copy(pendingScrollItemId = null) }
            }
            runCatching { getCreaturesPage(page = page, pageSize = PAGE_SIZE) }
                .onSuccess { pageResult -> handleSuccess(pageResult, reset) }
                .onFailure { throwable -> handleFailure(throwable) }
        }
    }

    private fun handleSuccess(result: CreaturePage, reset: Boolean) {
        nextPage = result.nextPage
        val currentSearchTarget = if (reset) pendingSearchTargetId else null
        val combinedItems = mutableState.value.run {
            if (reset) result.items else items + result.items
        }.distinctBy { it.id }
        val searchMatch = currentSearchTarget?.let { target ->
            combinedItems.firstOrNull { it.id.equals(target, ignoreCase = true) }?.id
        }
        val searchErrorMessage = when {
            currentSearchTarget != null && searchMatch == null -> notFoundMessage
            else -> null
        }
        if (reset) {
            pendingSearchTargetId = null
        }
        val searchCompleted = currentSearchTarget != null

        mutableState.update { prev ->
            prev.copy(
                items = combinedItems,
                totalCount = result.totalCount,
                isLoading = false,
                isPaginating = false,
                isRefreshing = false,
                errorMessage = searchErrorMessage,
                pendingScrollItemId = searchMatch ?: prev.pendingScrollItemId,
                isSearchInProgress = if (searchCompleted) false else prev.isSearchInProgress
            )
        }
    }

    private fun handleFailure(throwable: Throwable) {
        mutableState.update {
            it.copy(
                isLoading = false,
                isPaginating = false,
                isRefreshing = false,
                errorMessage = throwable.message ?: "發生未知錯誤",
                isSearchInProgress = false
            )
        }
        pendingSearchTargetId = null
    }

    private fun observeSourceChanges() {
        viewModelScope.launch {
            sourceController.source.drop(1).collect { newSource ->
                loadingJob?.cancel()
                nextPage = 0
                mutableState.value = CreatureListState(source = newSource)
                fetchPage(reset = true)
            }
        }
    }

    private fun updateSearchQuery(raw: String) {
        val sanitized = raw.filter { it.isDigit() }
        mutableState.update { it.copy(searchQuery = sanitized) }
    }

    private fun searchFromNumber(raw: String) {
        val currentState = mutableState.value
        if (currentState.isSearchInProgress || currentState.isLoading || currentState.isPaginating) {
            return
        }
        val sanitized = raw.filter { it.isDigit() }
        if (sanitized.isBlank()) {
            mutableState.update { it.copy(errorMessage = invalidNumberMessage) }
            return
        }
        val number = sanitized.toLongOrNull()
        if (number == null || number < 0) {
            mutableState.update { it.copy(errorMessage = invalidNumberMessage) }
            return
        }
        val page = ((number - 1).coerceAtLeast(0) / PAGE_SIZE).coerceAtMost(Int.MAX_VALUE.toLong())
        pendingSearchTargetId = sanitized
        nextPage = page.toInt()
        mutableState.update {
            it.copy(
                searchQuery = sanitized,
                errorMessage = null,
                pendingScrollItemId = null,
                isSearchInProgress = true
            )
        }
        fetchPage(reset = true)
    }

    private fun clearScrollTarget() {
        mutableState.update { it.copy(pendingScrollItemId = null) }
    }

    companion object {
        private const val PAGE_SIZE = 24
    }
}

