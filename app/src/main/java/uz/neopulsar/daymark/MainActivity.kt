package uz.neopulsar.daymark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import uz.neopulsar.daymark.ui.DaymarkScreen
import uz.neopulsar.daymark.ui.theme.DaymarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DaymarkTheme { DaymarkScreen() } }
    }
}
