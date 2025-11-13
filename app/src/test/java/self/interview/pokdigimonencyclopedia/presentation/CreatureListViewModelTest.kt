package self.interview.pokdigimonencyclopedia.presentation

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import self.interview.pokdigimonencyclopedia.MainDispatcherRule
import self.interview.pokdigimonencyclopedia.R
import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreatureFact
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSummary
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository
import self.interview.pokdigimonencyclopedia.domain.source.CreatureSourceController
import self.interview.pokdigimonencyclopedia.domain.usecase.GetCreaturesPageUseCase
import self.interview.pokdigimonencyclopedia.presentation.list.CreatureListIntent
import self.interview.pokdigimonencyclopedia.presentation.list.CreatureListViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class CreatureListViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val context = mockk<Context>()
    private val fakeRepository = ConfigurableCreatureRepository()
    private val getCreaturesPage = GetCreaturesPageUseCase(fakeRepository)

    @Before
    fun setUp() {
        fakeRepository.reset()
        every { context.getString(R.string.list_search_invalid) } returns "Invalid number"
        every { context.getString(R.string.list_search_not_found) } returns "Not found"
    }

    @Test
    fun `initial load populates items`() = runTest {
        // Arrange
        val sourceController = CreatureSourceController(CreatureSource.POKEMON)
        val viewModel = createViewModel(sourceController)

        // Act
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals(2, state.items.size)
        assertEquals("001", state.items.first().id)
        assertEquals(listOf(0), fakeRepository.requestedPages)
    }

    @Test
    fun `load next page appends data`() = runTest {
        // Arrange
        val sourceController = CreatureSourceController(CreatureSource.DIGIMON)
        val viewModel = createViewModel(sourceController)
        advanceUntilIdle()

        // Act
        viewModel.onIntent(CreatureListIntent.LoadNextPage)
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals(4, state.items.size)
        assertEquals("page1-item1", state.items[2].id)
        assertEquals(listOf(0, 1), fakeRepository.requestedPages)
    }

    @Test
    fun `toggle source clears items and reloads`() = runTest {
        // Arrange
        val sourceController = CreatureSourceController(CreatureSource.POKEMON)
        val viewModel = createViewModel(sourceController)
        advanceUntilIdle()

        // Act
        viewModel.onIntent(CreatureListIntent.ToggleSource)
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals(CreatureSource.DIGIMON, state.source)
        assertEquals(2, state.items.size)
        assertEquals(listOf(0, 0), fakeRepository.requestedPages)
    }

    @Test
    fun `searchFromNumber with invalid input shows validation error`() = runTest {
        // Arrange
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.onIntent(CreatureListIntent.SearchFromNumber("abc"))

        // Assert
        val state = viewModel.state.value
        assertEquals("Invalid number", state.errorMessage)
        assertFalse(state.isSearchInProgress)
        assertEquals(listOf(0), fakeRepository.requestedPages)
    }

    @Test
    fun `searchFromNumber sets pending scroll target when match found`() = runTest {
        // Arrange
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.onIntent(CreatureListIntent.SearchFromNumber("001"))
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals("001", state.pendingScrollItemId)
        assertNull(state.errorMessage)
        assertFalse(state.isSearchInProgress)
        assertEquals(listOf(0, 0), fakeRepository.requestedPages)
    }

    @Test
    fun `searchFromNumber surfaces not found error when id missing`() = runTest {
        // Arrange
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        viewModel.onIntent(CreatureListIntent.SearchFromNumber("999"))
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals("Not found", state.errorMessage)
        assertNull(state.pendingScrollItemId)
        assertFalse(state.isSearchInProgress)
        assertEquals(listOf(0, 41), fakeRepository.requestedPages)
    }

    @Test
    fun `fetch failure exposes error message and clears search`() = runTest {
        // Arrange
        val viewModel = createViewModel()
        advanceUntilIdle()
        fakeRepository.failWith(IllegalStateException("network down"))

        // Act
        viewModel.onIntent(CreatureListIntent.LoadNextPage)
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals("network down", state.errorMessage)
        assertFalse(state.isPaginating)
        assertFalse(state.isSearchInProgress)
        assertNull(state.pendingScrollItemId)
    }

    private fun createViewModel(
        sourceController: CreatureSourceController = CreatureSourceController(CreatureSource.POKEMON)
    ): CreatureListViewModel {
        return CreatureListViewModel(
            getCreaturesPage = getCreaturesPage,
            sourceController = sourceController,
            appContext = context
        )
    }

    private class ConfigurableCreatureRepository : CreatureRepository {
        val requestedPages = mutableListOf<Int>()
        private val pageResponses = mutableMapOf<Int, CreaturePage>()
        private var forcedError: Throwable? = null

        fun reset() {
            requestedPages.clear()
            forcedError = null
            pageResponses.clear()
            pageResponses[0] = CreaturePage(
                items = listOf(
                    CreatureSummary(id = "001", displayName = "Bulbasaur", imageUrl = ""),
                    CreatureSummary(id = "002", displayName = "Ivysaur", imageUrl = "")
                ),
                nextPage = 1,
                totalCount = 4
            )
            pageResponses[1] = CreaturePage(
                items = listOf(
                    CreatureSummary(id = "page1-item1", displayName = "Venusaur", imageUrl = ""),
                    CreatureSummary(id = "page1-item2", displayName = "Charmander", imageUrl = "")
                ),
                nextPage = null,
                totalCount = 4
            )
        }

        fun failWith(throwable: Throwable) {
            forcedError = throwable
        }

        override suspend fun getPage(page: Int, pageSize: Int): CreaturePage {
            requestedPages.add(page)
            forcedError?.let { throw it }
            return pageResponses[page] ?: CreaturePage(
                items = emptyList(),
                nextPage = null,
                totalCount = 0
            )
        }

        override suspend fun getDetail(id: String): CreatureDetail {
            return CreatureDetail(
                id = id,
                displayName = "Fake",
                imageUrl = null,
                description = null,
                types = emptyList(),
                attributes = emptyList(),
                facts = listOf(CreatureFact("id", id))
            )
        }
    }
}

