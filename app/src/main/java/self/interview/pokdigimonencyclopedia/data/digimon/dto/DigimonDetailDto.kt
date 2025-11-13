package self.interview.pokdigimonencyclopedia.data.digimon.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DigimonDetailDto(
    val id: String,
    val name: String,
    val descriptions: List<DigimonDescriptionDto>?,
    val images: List<DigimonImageDto>?,
    val levels: List<DigimonLevelDto>?,
    val attributes: List<DigimonAttributeDto>?,
    val types: List<DigimonTypeDto>?
)

@JsonClass(generateAdapter = true)
data class DigimonDescriptionDto(
    val language: String,
    val description: String
)

@JsonClass(generateAdapter = true)
data class DigimonImageDto(
    val href: String
)

@JsonClass(generateAdapter = true)
data class DigimonLevelDto(
    val level: String
)

@JsonClass(generateAdapter = true)
data class DigimonAttributeDto(
    val attribute: String
)

@JsonClass(generateAdapter = true)
data class DigimonTypeDto(
    val type: String
)

