package self.interview.pokdigimonencyclopedia.data.digimon.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DigimonListDto(
    val content: List<DigimonListItemDto>,
    val pageable: DigimonPageableDto?
)

@JsonClass(generateAdapter = true)
data class DigimonListItemDto(
    val id: String,
    val name: String,
    val href: String,
    val image: String?
)

@JsonClass(generateAdapter = true)
data class DigimonPageableDto(
    @Json(name = "currentPage") val currentPage: Int,
    @Json(name = "elementsOnPage") val elementsOnPage: Int,
    @Json(name = "totalElements") val totalElements: Int,
    @Json(name = "totalPages") val totalPages: Int,
    @Json(name = "previousPage") val previousPage: String?,
    @Json(name = "nextPage") val nextPage: String?
)

