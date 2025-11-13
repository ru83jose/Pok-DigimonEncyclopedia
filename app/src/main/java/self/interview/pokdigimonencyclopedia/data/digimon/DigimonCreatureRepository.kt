package self.interview.pokdigimonencyclopedia.data.digimon

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import self.interview.pokdigimonencyclopedia.core.toDisplayName
import self.interview.pokdigimonencyclopedia.data.digimon.api.DigimonApi
import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreatureFact
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSummary
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository

@Singleton
class DigimonCreatureRepository @Inject constructor(
    private val api: DigimonApi
) : CreatureRepository {

    override suspend fun getPage(page: Int, pageSize: Int): CreaturePage = withContext(Dispatchers.IO) {
        val response = api.getDigimon(page = page, pageSize = pageSize)
        val items = response.content.map { item ->
            CreatureSummary(
                id = item.id,
                displayName = item.name.toDisplayName(),
                imageUrl = item.image.orEmpty(),
                subtitle = "Digimon"
            )
        }

        val pageable = response.pageable
            ?: error("Digimon API response missing pageable metadata")

        val currentPage = pageable.currentPage
        val currentPageSize = pageSize
        val loadedSoFar = (currentPage * currentPageSize) + pageable.elementsOnPage
        val hasMore = pageable.nextPage?.isNotBlank() == true && loadedSoFar < pageable.totalElements

        CreaturePage(
            items = items,
            nextPage = if (hasMore) currentPage + 1 else null,
            totalCount = pageable.totalElements
        )
    }

    override suspend fun getDetail(id: String): CreatureDetail = withContext(Dispatchers.IO) {
        val detail = api.getDigimonDetail(id)

        val description = detail.descriptions
            ?.firstOrNull { it.language.startsWith("en", ignoreCase = true) }
            ?.description

        val image = detail.images?.firstOrNull()?.href
        val types = detail.types?.map { it.type.toDisplayName() }.orEmpty()
        val attributes = detail.attributes?.map { it.attribute.toDisplayName() }.orEmpty()
        val levels = detail.levels?.map { it.level.toDisplayName() }.orEmpty()

        CreatureDetail(
            id = detail.id,
            displayName = detail.name.toDisplayName(),
            imageUrl = image,
            description = description,
            types = types,
            attributes = attributes,
            facts = buildList {
                if (levels.isNotEmpty()) {
                    add(CreatureFact(label = "Levels", value = levels.joinToString()))
                }
                if (attributes.isNotEmpty()) {
                    add(CreatureFact(label = "Attributes", value = attributes.joinToString()))
                }
                if (types.isNotEmpty()) {
                    add(CreatureFact(label = "Types", value = types.joinToString()))
                }
            }
        )
    }
}

