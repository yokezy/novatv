package app.nova.tv.television

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.onFocusChanged
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared focus treatment for NOVA's TV controls.
 *
 * A focused item must remain obvious at a viewing distance without relying
 * on color alone: the surface changes and a clear outline is drawn.
 */
@Composable
internal fun NovaTvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(14.dp),
    cornerRadius: Dp = 14.dp,
    selected: Boolean = false,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val surface = when {
        selected -> Color(0xFFF2F2F4)
        focused -> Color(0xFF29292D)
        else -> Color(0xFF171719)
    }
    val foreground = if (selected) Color(0xFF09090B) else Color(0xFFF2F2F4)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .focusable(enabled),
        shape = shape,
        color = surface,
        contentColor = foreground,
        border = when {
            focused && !selected -> BorderStroke(2.dp, Color.White)
            selected -> BorderStroke(1.dp, Color(0xFFF2F2F4))
            else -> BorderStroke(1.dp, Color(0xFF343438))
        },
        content = { content() }
    )
}
