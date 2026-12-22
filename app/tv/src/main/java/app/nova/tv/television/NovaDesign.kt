package app.nova.tv.television

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Single source of truth for the NOVA television design language.
 * Keep visual decisions here so every screen evolves as one system.
 */
internal object NovaDesign {
    val Canvas = Color(0xFF080809)
    val Surface = Color(0xFF151517)
    val SurfaceRaised = Color(0xFF202023)
    val SurfaceSoft = Color(0xFF29292D)
    val Primary = Color(0xFFF4F4F5)
    val Secondary = Color(0xFFA1A1A8)
    val Muted = Color(0xFF77777F)
    val Divider = Color(0xFF303035)
    val Focus = Color(0xFFF4F4F5)

    val HeroSurface = Brush.horizontalGradient(
        listOf(Color(0xFF171719), Color(0xFF202023), Color(0xFF171719))
    )

    val ScreenMargin = 64.dp
    val ScreenTopBottom = 34.dp
    val HeaderGap = 42.dp
    val NavigationGap = 12.dp
    val SectionGap = 30.dp
    val ContentGap = 18.dp

    val RadiusSmall = 10.dp
    val RadiusMedium = 16.dp
    val RadiusLarge = 22.dp
    val RadiusHero = 26.dp

    val HeadingSize = 22.sp
    val SectionTitleSize = 40.sp
    val BodySize = 15.sp
    val CaptionSize = 12.sp
    val MetadataSize = 10.sp
}
