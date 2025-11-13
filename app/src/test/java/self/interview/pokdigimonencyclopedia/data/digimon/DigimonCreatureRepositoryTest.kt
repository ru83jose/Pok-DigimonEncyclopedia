package self.interview.pokdigimonencyclopedia.data.digimon

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import self.interview.pokdigimonencyclopedia.data.digimon.api.DigimonApi
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonAttributeDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonDescriptionDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonDetailDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonImageDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonLevelDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonListDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonListItemDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonPageableDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonTypeDto
import self.interview.pokdigimonencyclopedia.domain.model.CreatureFact

class DigimonCreatureRepositoryTest {

    private val api = mockk<DigimonApi>()
    private val repository = DigimonCreatureRepository(api)

    @Test
    fun `getPage maps digimon list and next page`() = runTest {
        // Arrange
        val dto = DigimonListDto(
            content = listOf(
                DigimonListItemDto(id = "agumon", name = "agumon", href = "", image = "image-1"),
                DigimonListItemDto(id = "gabumon", name = "gabumon", href = "", image = null)
            ),
            pageable = DigimonPageableDto(
                currentPage = 0,
                elementsOnPage = 2,
                totalElements = 10,
                totalPages = 5,
                previousPage = null,
                nextPage = "1"
            )
        )
        coEvery { api.getDigimon(page = 0, pageSize = 2) } returns dto

        // Act
        val page = repository.getPage(page = 0, pageSize = 2)

        // Assert
        assertEquals(2, page.items.size)
        assertEquals("Agumon", page.items.first().displayName)
        assertEquals("Digimon", page.items.first().subtitle)
        assertEquals(1, page.nextPage)
        assertEquals(10, page.totalCount)
    }

    @Test(expected = IllegalStateException::class)
    fun `getPage throws when pageable metadata missing`() = runTest {
        // Arrange
        val dto = DigimonListDto(
            content = emptyList(),
            pageable = null
        )
        coEvery { api.getDigimon(page = any(), pageSize = any()) } returns dto

        // Act
        repository.getPage(page = 0, pageSize = 5)
    }

    @Test
    fun `getDetail maps optional fields and english description`() = runTest {
        // Arrange
        val dto = DigimonDetailDto(
            id = "123",
            name = "mega-kabuterimon",
            descriptions = listOf(
                DigimonDescriptionDto(language = "jp", description = "日本語"),
                DigimonDescriptionDto(language = "en-us", description = "Mighty insectoid Digimon.")
            ),
            images = listOf(DigimonImageDto(href = "https://digimon.com/mega.png")),
            levels = listOf(DigimonLevelDto(level = "mega")),
            attributes = listOf(DigimonAttributeDto(attribute = "vaccine")),
            types = listOf(DigimonTypeDto(type = "insectoid"))
        )
        coEvery { api.getDigimonDetail(id = "123") } returns dto

        // Act
        val detail = repository.getDetail("123")

        // Assert
        assertEquals("123", detail.id)
        assertEquals("Mega Kabuterimon", detail.displayName)
        assertEquals("https://digimon.com/mega.png", detail.imageUrl)
        assertEquals("Mighty insectoid Digimon.", detail.description)
        assertEquals(listOf("Insectoid"), detail.types)
        assertEquals(listOf("Vaccine"), detail.attributes)
        assertEquals("Levels", detail.facts.first().label)
    }

    @Test
    fun `getDetail returns empty facts when metadata missing`() = runTest {
        // Arrange
        val dto = DigimonDetailDto(
            id = "456",
            name = "numemon",
            descriptions = null,
            images = null,
            levels = null,
            attributes = null,
            types = null
        )
        coEvery { api.getDigimonDetail(id = "456") } returns dto

        // Act
        val detail = repository.getDetail("456")

        // Assert
        assertEquals("Numemon", detail.displayName)
        assertNull(detail.imageUrl)
        assertNull(detail.description)
        assertEquals(emptyList<String>(), detail.types)
        assertEquals(emptyList<String>(), detail.attributes)
        assertEquals(emptyList<CreatureFact>(), detail.facts)
    }
}

