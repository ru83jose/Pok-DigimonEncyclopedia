package self.interview.pokdigimonencyclopedia.domain.model

data class CreaturePage(
    val items: List<CreatureSummary>,
    val nextPage: Int?,
    val totalCount: Int
)

