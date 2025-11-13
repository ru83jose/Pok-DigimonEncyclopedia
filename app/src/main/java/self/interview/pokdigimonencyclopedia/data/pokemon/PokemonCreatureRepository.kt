package self.interview.pokdigimonencyclopedia.data.pokemon

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import self.interview.pokdigimonencyclopedia.core.toDisplayName
import self.interview.pokdigimonencyclopedia.data.pokemon.api.PokemonApi
import self.interview.pokdigimonencyclopedia.data.pokemon.dto.PokemonSpeciesDto
import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreatureFact
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSummary
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository

@Singleton
class PokemonCreatureRepository @Inject constructor(
    private val api: PokemonApi
) : CreatureRepository {

    override suspend fun getPage(page: Int, pageSize: Int): CreaturePage = withContext(Dispatchers.IO) {
        val offset = page * pageSize
        val response = api.getPokemon(offset = offset, limit = pageSize)
        val items = response.results.map { result ->
            val id = result.url.trimEnd('/').split("/").last()
            CreatureSummary(
                id = id,
                displayName = result.name.toDisplayName(),
                imageUrl = buildArtworkUrl(id),
                subtitle = "Pokémon #$id"
            )
        }
        CreaturePage(
            items = items,
            nextPage = response.next?.let { page + 1 },
            totalCount = response.count
        )
    }

    override suspend fun getDetail(id: String): CreatureDetail = withContext(Dispatchers.IO) {
        val detail = api.getPokemonDetail(id)
        val species = api.getPokemonSpecies(id)
        val name = detail.name.toDisplayName()
        val primaryImage = detail.sprites.other?.officialArtwork?.frontDefault
            ?: detail.sprites.frontDefault
            ?: buildArtworkUrl(detail.id.toString())

        val description = species.pickEnglishFlavorText()?.let(::cleanFlavorText)
        val heightMeters = detail.height / 10.0
        val weightKg = detail.weight / 10.0
        val abilities = detail.abilities
            .sortedBy { it.slot }
            .map { slot ->
                val abilityName = slot.ability.name.toDisplayName()
                if (slot.isHidden) "$abilityName (Hidden Ability)" else abilityName
            }
        val habitat = species.habitat?.name?.toDisplayName()
        val generation = species.generation?.name?.toDisplayName()

        CreatureDetail(
            id = detail.id.toString(),
            displayName = name,
            imageUrl = primaryImage,
            description = description,
            types = detail.types.sortedBy { it.slot }.map { it.type.name.toDisplayName() },
            attributes = abilities,
            facts = buildList {
                add(CreatureFact(label = "Height", value = "${formatDecimal(heightMeters)} m"))
                add(CreatureFact(label = "Weight", value = "${formatDecimal(weightKg)} kg"))
                detail.baseExperience?.let { exp ->
                    add(CreatureFact(label = "Base Experience", value = exp.toString()))
                }
                habitat?.let { add(CreatureFact(label = "Habitat", value = it)) }
                generation?.let { add(CreatureFact(label = "Generation", value = it)) }
            }
        )
    }

    private fun buildArtworkUrl(id: String): String {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
    }

    private fun PokemonSpeciesDto.pickEnglishFlavorText(): String? {
        return flavorTextEntries.firstOrNull { entry ->
            entry.language.name.equals("en", ignoreCase = true)
        }?.flavorText
    }

    private fun cleanFlavorText(raw: String): String {
        return raw
            .replace("\n", " ")
            .replace("\u000c", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun formatDecimal(value: Double): String = String.format(java.util.Locale.US, "%.1f", value)
}

