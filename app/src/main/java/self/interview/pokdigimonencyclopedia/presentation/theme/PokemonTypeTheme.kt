package self.interview.pokdigimonencyclopedia.presentation.theme

import androidx.compose.ui.graphics.Color

enum class PokemonTypePalette(
    override val displayName: String,
    override val backgroundColor: Color,
    override val contentColor: Color
) : CreatureTypePalette {
    Normal(
        displayName = "Normal",
        backgroundColor = Color(0xFFDEDEDE),
        contentColor = Color.Black
    ),
    Fire(
        displayName = "Fire",
        backgroundColor = Color(0xFFCB2417),
        contentColor = Color.White
    ),
    Water(
        displayName = "Water",
        backgroundColor = Color(0xFF1749C7),
        contentColor = Color.White
    ),
    Electric(
        displayName = "Electric",
        backgroundColor = Color(0xFFF8D030),
        contentColor = Color.Black
    ),
    Grass(
        displayName = "Grass",
        backgroundColor = Color(0xFF1C691F),
        contentColor = Color.White
    ),
    Ice(
        displayName = "Ice",
        backgroundColor = Color(0xFF42F1F1),
        contentColor = Color.Black
    ),
    Steel(
        displayName = "Steel",
        backgroundColor = Color(0xFFACACAF),
        contentColor = Color.Black
    ),
    Dragon(
        displayName = "Dragon",
        backgroundColor = Color(0xFF7038F8),
        contentColor = Color.White
    ),
    Psychic(
        displayName = "Psychic",
        backgroundColor = Color(0xFFF85888),
        contentColor = Color.White
    ),
    Poison(
        displayName = "Poison",
        backgroundColor = Color(0xFFA040A0),
        contentColor = Color.White
    ),
    Ghost(
        displayName = "Ghost",
        backgroundColor = Color(0xFF705898),
        contentColor = Color.White
    ),
    Fighting(
        displayName = "Fighting",
        backgroundColor = Color(0xFF7E312B),
        contentColor = Color.White
    ),
    Ground(
        displayName = "Ground",
        backgroundColor = Color(0xFF9A770E),
        contentColor = Color.White
    ),
    Rock(
        displayName = "Rock",
        backgroundColor = Color(0xFFB2A164),
        contentColor = Color.Black
    ),
    Flying(
        displayName = "Flying",
        backgroundColor = Color(0xFFA6BCE8),
        contentColor = Color.Black
    ),
    Dark(
        displayName = "Dark",
        backgroundColor = Color(0xFF3D3B39),
        contentColor = Color.White
    ),
    Bug(
        displayName = "Bug",
        backgroundColor = Color(0xFF90E56C),
        contentColor = Color.Black
    ),
    Fairy(
        displayName = "Fairy",
        backgroundColor = Color(0xFFE8A0D5),
        contentColor = Color.Black
    ),
    Unknown(
        displayName = "Unknown",
        backgroundColor = Color.White,
        contentColor = Color.Black
    );

    companion object {
        fun findByName(typeName: String): PokemonTypePalette {
            return entries.firstOrNull { palette ->
                palette.displayName.equals(typeName, ignoreCase = true)
            } ?: Unknown
        }
    }
}


