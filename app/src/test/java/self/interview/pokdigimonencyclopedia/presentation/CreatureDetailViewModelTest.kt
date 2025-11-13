package self.interview.pokdigimonencyclopedia.presentation

import androidx.lifecycle.SavedStateHandle
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import self.interview.pokdigimonencyclopedia.MainDispatcherRule
import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreatureFact
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource
import self.interview.pokdigimonencyclopedia.domain.source.CreatureSourceController
import self.interview.pokdigimonencyclopedia.domain.usecase.GetCreatureDetailUseCase
import self.interview.pokdigimonencyclopedia.presentation.detail.CreatureDetailIntent
import self.interview.pokdigimonencyclopedia.presentation.detail.CreatureDetailViewModel
import self.interview.pokdigimonencyclopedia.presentation.navigation.EncyclopediaRoute

@OptIn(ExperimentalCoroutinesApi::class)
class CreatureDetailViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val getCreatureDetail = mockk<GetCreatureDetailUseCase>()
    private lateinit var sourceController: CreatureSourceController
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        sourceController = CreatureSourceController(CreatureSource.POKEMON)
        savedStateHandle = SavedStateHandle(
            mapOf(EncyclopediaRoute.Detail.creatureIdArg to "25")
        )
    }

    @Test
    fun `initial load fetches creature detail`() = runTest {
        // Arrange
        val detail = sampleDetail()
        coEvery { getCreatureDetail("25") } returns detail
        val viewModel = createViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(detail, state.creature)
        assertNull(state.errorMessage)
    }

    @Test
    fun `retry after failure clears error and reloads`() = runTest {
        // Arrange
        val detail = sampleDetail()
        coEvery { getCreatureDetail("25") } throws IllegalStateException("boom") andThen detail
        val viewModel = createViewModel()
        advanceUntilIdle()
        val failedState = viewModel.state.value
        assertEquals("boom", failedState.errorMessage)

        // Act
        viewModel.onIntent(CreatureDetailIntent.Retry)
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(detail, state.creature)
        assertNull(state.errorMessage)
    }

    @Test
    fun `source change updates state while preserving detail`() = runTest {
        // Arrange
        val detail = sampleDetail()
        coEvery { getCreatureDetail("25") } returns detail
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Act
        sourceController.toggle()
        advanceUntilIdle()

        // Assert
        val state = viewModel.state.value
        assertEquals(CreatureSource.DIGIMON, state.source)
        assertEquals(detail, state.creature)
    }

    private fun createViewModel(): CreatureDetailViewModel {
        return CreatureDetailViewModel(
            savedStateHandle = savedStateHandle,
            getCreatureDetail = getCreatureDetail,
            sourceController = sourceController
        )
    }

    private fun sampleDetail(): CreatureDetail {
        return CreatureDetail(
            id = "25",
            displayName = "Pikachu",
            imageUrl = "https://example.com/pika.png",
            description = "Electric mouse",
            types = listOf("Electric"),
            attributes = listOf("Static"),
            facts = listOf(CreatureFact(label = "Height", value = "0.4 m"))
        )
    }
}

