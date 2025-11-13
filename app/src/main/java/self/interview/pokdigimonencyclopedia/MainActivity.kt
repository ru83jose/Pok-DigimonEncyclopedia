package self.interview.pokdigimonencyclopedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import dagger.hilt.android.AndroidEntryPoint
import self.interview.pokdigimonencyclopedia.presentation.EncyclopediaApp
import self.interview.pokdigimonencyclopedia.ui.theme.EncyclopediaTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            EncyclopediaTheme {
                EncyclopediaApp()
            }
        }
    }
}