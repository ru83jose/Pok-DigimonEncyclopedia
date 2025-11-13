package self.interview.pokdigimonencyclopedia.domain.source

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource

@OptIn(ExperimentalCoroutinesApi::class)
class CreatureSourceControllerTest {

    @Test
    fun `setSource ignores identical value`() {
        // Arrange
        val controller = CreatureSourceController(CreatureSource.POKEMON)

        // Act
        controller.setSource(CreatureSource.POKEMON)

        // Assert
        assertEquals(CreatureSource.POKEMON, controller.current)
    }

    @Test
    fun `setSource updates current source`() {
        // Arrange
        val controller = CreatureSourceController(CreatureSource.POKEMON)

        // Act
        controller.setSource(CreatureSource.DIGIMON)

        // Assert
        assertEquals(CreatureSource.DIGIMON, controller.current)
    }

    @Test
    fun `toggle emits alternate source`() = runTest {
        // Arrange
        val controller = CreatureSourceController(CreatureSource.POKEMON)

        // Act
        controller.toggle()

        // Assert
        val firstEmission = controller.source.first()
        assertEquals(CreatureSource.DIGIMON, firstEmission)
    }
}

