package self.interview.pokdigimonencyclopedia.domain.model

data class CreatureDetail(
    val id: String,
    val displayName: String,
    val imageUrl: String?,
    val description: String?,
    val types: List<String>,
    val attributes: List<String>,
    val facts: List<CreatureFact>
)

