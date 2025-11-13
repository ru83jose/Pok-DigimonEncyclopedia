package self.interview.pokdigimonencyclopedia.core

fun String.toDisplayName(): String {
    if (isBlank()) return this
    return lowercase().split("-", "_", " ").joinToString(" ") { part ->
        part.replaceFirstChar { char -> char.titlecase() }
    }
}

