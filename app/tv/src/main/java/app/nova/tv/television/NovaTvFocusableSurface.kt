package app.nova.tv.television

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    shape: Shape = RoundedCornerShape(NovaDesign.RadiusMedium),
    selected: Boolean = false,
    enabled: Boolean = true,
    onFocusStateChanged: ((Boolean) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val surface = when {
        selected -> NovaDesign.SurfaceSelected
        focused -> NovaDesign.SurfaceSoft
        else -> NovaDesign.Surface
    }
    val foreground = if (selected) NovaDesign.FocusText else NovaDesign.Primary

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .onFocusChanged {
                focused = it.isFocused
                onFocusStateChanged?.invoke(it.isFocused)
            }
            .focusable(enabled),
        shape = shape,
        color = surface,
        contentColor = foreground,
        border = when {
            focused && !selected -> BorderStroke(2.dp, NovaDesign.Focus)
            selected -> BorderStroke(1.dp, NovaDesign.SurfaceSelected)
            else -> BorderStroke(1.dp, NovaDesign.Divider)
        },
        content = { content() }
    )
}
