package self.interview.pokdigimonencyclopedia.domain.model

data class CreatureSummary(
    val id: String,
    val displayName: String,
    val imageUrl: String,
    val subtitle: String? = null
)

