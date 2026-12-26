package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.domain.SectionKind

internal data class Tone(val container: Color, val accent: Color)

private val lightTones = mapOf(
    SectionKind.WHY to Tone(Color(0xFFE3EEFF), Color(0xFF1D4ED8)),
    SectionKind.WARNING to Tone(Color(0xFFFFE9E7), Color(0xFFB3261E)),
    SectionKind.EXAMPLE to Tone(Color(0xFFE2F5E6), Color(0xFF166534)),
    SectionKind.BEGINNER to Tone(Color(0xFFF0E9FF), Color(0xFF6D28D9)),
    SectionKind.SECURITY to Tone(Color(0xFFFFF1D6), Color(0xFF92400E)),
    SectionKind.EXTRA to Tone(Color(0xFFDEF4F4), Color(0xFF0F6468)),
    SectionKind.SOURCE to Tone(Color(0xFFFFFFFF), Color(0xFF334155)),
    SectionKind.QUIZ to Tone(Color(0xFFF4E4FF), Color(0xFF7924A3)),
    SectionKind.LAB to Tone(Color(0xFFDCF2FB), Color(0xFF075985))
)

private val darkTones = mapOf(
    SectionKind.WHY to Tone(Color(0xFF172C51), Color(0xFF93B7FF)),
    SectionKind.WARNING to Tone(Color(0xFF481F26), Color(0xFFFFAAA6)),
    SectionKind.EXAMPLE to Tone(Color(0xFF183B2B), Color(0xFF86D9A2)),
    SectionKind.BEGINNER to Tone(Color(0xFF33234D), Color(0xFFC6A5FF)),
    SectionKind.SECURITY to Tone(Color(0xFF432F16), Color(0xFFFFD087)),
    SectionKind.EXTRA to Tone(Color(0xFF153B3D), Color(0xFF7CDBD8)),
    SectionKind.SOURCE to Tone(Color(0xFF252D3A), Color(0xFFCBD5E1)),
    SectionKind.QUIZ to Tone(Color(0xFF39234B), Color(0xFFE4A8FF)),
    SectionKind.LAB to Tone(Color(0xFF123B46), Color(0xFF77D8F2))
)

/** Section colours for both themes. */
@Composable
internal fun lightTone(kind: SectionKind): Tone? =
    if (MaterialTheme.colorScheme.background.luminance() > 0.5f) lightTones.getValue(kind) else darkTones.getValue(kind)

/** A thick bar on the reading-start edge. */
internal fun Modifier.startStripe(color: Color): Modifier = drawBehind {
    val width = 5.dp.toPx()
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
    drawRect(color, Offset(x, 0f), Size(width, size.height))
}

/** An icon on a coloured square in either theme. */
@Composable
internal fun IconBadge(icon: ImageVector, kind: SectionKind) {
    val tone = lightTone(kind)
    if (tone == null) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    } else {
        Box(Modifier.size(36.dp).background(tone.container, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tone.accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
internal fun labCardColors(): CardColors {
    val tone = lightTone(SectionKind.LAB) ?: return CardDefaults.cardColors()
    return CardDefaults.cardColors(containerColor = tone.container)
}
