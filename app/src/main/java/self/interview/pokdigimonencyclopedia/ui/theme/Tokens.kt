package self.interview.pokdigimonencyclopedia.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object ColorTokens {
    val white = Color(0xFFFFFFFF)
    val black = Color(0xFF000000)
    val borderLight = NoirOutline
}

val EncyclopediaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val EncyclopediaTypography = Typography()

