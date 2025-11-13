package self.interview.pokdigimonencyclopedia.data.pokemon.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PokemonListDto(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonResultDto>
)

@JsonClass(generateAdapter = true)
data class PokemonResultDto(
    val name: String,
    val url: String
)

