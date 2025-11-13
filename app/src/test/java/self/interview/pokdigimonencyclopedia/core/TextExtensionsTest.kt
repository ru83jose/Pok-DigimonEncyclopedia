package self.interview.pokdigimonencyclopedia.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TextExtensionsTest {

    @Test
    fun `toDisplayName capitalizes simple word`() {
        // Arrange
        val input = "pikachu"

        // Act
        val actual = input.toDisplayName()

        // Assert
        assertEquals("Pikachu", actual)
    }

    @Test
    fun `toDisplayName splits hyphen and underscore`() {
        // Arrange
        val input = "mr-mime_jr"

        // Act
        val actual = input.toDisplayName()

        // Assert
        assertEquals("Mr Mime Jr", actual)
    }

    @Test
    fun `toDisplayName keeps blank string unchanged`() {
        // Arrange
        val input = ""

        // Act
        val actual = input.toDisplayName()

        // Assert
        assertEquals("", actual)
    }
}

