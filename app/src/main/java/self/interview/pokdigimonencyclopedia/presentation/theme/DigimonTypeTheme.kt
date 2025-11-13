package self.interview.pokdigimonencyclopedia.presentation.theme

import androidx.compose.ui.graphics.Color

enum class DigimonTypePalette(
    override val displayName: String,
    override val backgroundColor: Color,
    override val contentColor: Color
) : CreatureTypePalette {
    Fire(
        displayName = "Fire",
        backgroundColor = Color(0xFFFF5733),
        contentColor = Color.White
    ),
    Water(
        displayName = "Water",
        backgroundColor = Color(0xFF33C7FF),
        contentColor = Color.Black
    ),
    Plant(
        displayName = "Plant",
        backgroundColor = Color(0xFF4CAF50),
        contentColor = Color.White
    ),
    Earth(
        displayName = "Earth",
        backgroundColor = Color(0xFF795548),
        contentColor = Color.White
    ),
    Electric(
        displayName = "Electric",
        backgroundColor = Color(0xFFFFEB3B),
        contentColor = Color.Black
    ),
    Steel(
        displayName = "Steel",
        backgroundColor = Color(0xFFB0B0B0),
        contentColor = Color.Black
    ),
    Dragon(
        displayName = "Dragon",
        backgroundColor = Color(0xFF9C27B0),
        contentColor = Color.White
    ),
    DragonKing(
        displayName = "Dragon King",
        backgroundColor = Color(0xFF3E2723),
        contentColor = Color.White
    ),
    Mystic(
        displayName = "Mystic",
        backgroundColor = Color(0xFF009688),
        contentColor = Color.White
    ),
    Demon(
        displayName = "Demon",
        backgroundColor = Color(0xFFC62828),
        contentColor = Color.White
    ),
    Phantom(
        displayName = "Phantom",
        backgroundColor = Color(0xFF000000),
        contentColor = Color.White
    ),
    Light(
        displayName = "Light",
        backgroundColor = Color(0xFFFFEB3B),
        contentColor = Color.Black
    ),
    Darkness(
        displayName = "Darkness",
        backgroundColor = Color(0xFF212121),
        contentColor = Color.White
    ),
    Beast(
        displayName = "Beast",
        backgroundColor = Color(0xFF6A0DAD),
        contentColor = Color.White
    ),
    Ninja(
        displayName = "Ninja",
        backgroundColor = Color(0xFF303F9F),
        contentColor = Color.White
    ),
    Martial(
        displayName = "Martial",
        backgroundColor = Color(0xFFC30C30),
        contentColor = Color.White
    ),
    Bird(
        displayName = "Bird",
        backgroundColor = Color(0xFFF0F0F0),
        contentColor = Color.Black
    ),
    Evolution(
        displayName = "Evolution",
        backgroundColor = Color(0xFFFFCC00),
        contentColor = Color.Black
    ),
    Unknown(
        displayName = "Unknown",
        backgroundColor = Color(0xFF6A6A6A),
        contentColor = Color.White
    );

    companion object {
        fun findByName(typeName: String): DigimonTypePalette {
            return entries.firstOrNull { palette ->
                palette.displayName.equals(typeName, ignoreCase = true)
            } ?: Unknown
        }
    }
}


