package self.interview.pokdigimonencyclopedia.data.pokemon.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PokemonSpeciesDto(
    @Json(name = "flavor_text_entries") val flavorTextEntries: List<PokemonFlavorTextEntryDto> = emptyList(),
    val habitat: PokemonNamedResourceDto?,
    val generation: PokemonNamedResourceDto?
)

@JsonClass(generateAdapter = true)
data class PokemonFlavorTextEntryDto(
    @Json(name = "flavor_text") val flavorText: String,
    val language: PokemonNamedResourceDto
)

@JsonClass(generateAdapter = true)
data class PokemonNamedResourceDto(
    val name: String
)


