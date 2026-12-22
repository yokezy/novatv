package app.nova.tv.television

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * NOVA Home's single visual language.
 *
 * Tokens are deliberately semantic: screens should describe hierarchy and
 * interaction, not invent local colors, radii or spacing values.
 */
internal object NovaDesign {
    // Surfaces
    val Canvas = Color(0xFF09090B)
    val Surface = Color(0xFF171719)
    val SurfaceRaised = Color(0xFF222225)
    val SurfaceSoft = Color(0xFF2B2B30)
    val SurfaceSelected = Color(0xFFF2F2F4)

    // Text and interaction
    val Primary = Color(0xFFF2F2F4)
    val Secondary = Color(0xFFB0B0B7)
    val Muted = Color(0xFF85858D)
    val Divider = Color(0xFF343438)
    val Focus = Color(0xFFF5F5F7)
    val FocusText = Color(0xFF09090B)
    val Overlay = Color(0x99000000)

    // Layout rhythm (TV / 10-foot interface)
    val ScreenMargin = 64.dp
    val ScreenTopBottom = 34.dp
    val HeaderGap = 42.dp
    val NavigationGap = 12.dp
    val SectionGap = 30.dp
    val ContentGap = 18.dp
    val PanelContentGap = 8.dp
    val RowGap = 16.dp
    val ControlHeight = 58.dp

    // Geometry
    val RadiusSmall = 10.dp
    val RadiusMedium = 16.dp
    val RadiusLarge = 22.dp
    val RadiusHero = 26.dp

    // Type scale
    val MetadataSize = 11.sp
    val CaptionSize = 13.sp
    val BodySize = 15.sp
    val HeadingSize = 22.sp
    val SectionTitleSize = 40.sp
    val PanelTitleSize = 19.sp
    val PanelValueSize = 25.sp
    val LogoSize = 25.sp
    val HeroBodySize = 16.sp
    val HeroTitleSize = 46.sp
}
