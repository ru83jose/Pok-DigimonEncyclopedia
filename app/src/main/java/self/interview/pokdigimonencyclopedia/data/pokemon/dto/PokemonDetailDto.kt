package self.interview.pokdigimonencyclopedia.data.pokemon.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    @Json(name = "base_experience") val baseExperience: Int?,
    val sprites: PokemonSpritesDto,
    val types: List<PokemonTypeSlotDto>,
    val abilities: List<PokemonAbilitySlotDto>
)

@JsonClass(generateAdapter = true)
data class PokemonSpritesDto(
    @Json(name = "front_default") val frontDefault: String?,
    val other: PokemonOtherSpritesDto?
)

@JsonClass(generateAdapter = true)
data class PokemonOtherSpritesDto(
    @Json(name = "official-artwork") val officialArtwork: PokemonOfficialArtworkDto?
)

@JsonClass(generateAdapter = true)
data class PokemonOfficialArtworkDto(
    @Json(name = "front_default") val frontDefault: String?
)

@JsonClass(generateAdapter = true)
data class PokemonTypeSlotDto(
    val slot: Int,
    val type: PokemonTypeDto
)

@JsonClass(generateAdapter = true)
data class PokemonTypeDto(
    val name: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class PokemonAbilitySlotDto(
    val slot: Int,
    @Json(name = "is_hidden") val isHidden: Boolean,
    val ability: PokemonAbilityDto
)

@JsonClass(generateAdapter = true)
data class PokemonAbilityDto(
    val name: String,
    val url: String
)
