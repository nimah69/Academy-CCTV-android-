package ir.cctvacademy.nativeapp.ui
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
@Composable fun AcademyTheme(dark:Boolean,content:@Composable ()->Unit) {
 val colors = if(dark) darkColorScheme(primary=Color(0xFF8AB4F8),secondary=Color(0xFF80CBC4),background=Color(0xFF101820),surface=Color(0xFF18232D))
 else lightColorScheme(primary=Color(0xFF174A72),secondary=Color(0xFF187C80),background=Color(0xFFF4F7FA),surface=Color.White)
 MaterialTheme(colorScheme=colors,content=content)
}
