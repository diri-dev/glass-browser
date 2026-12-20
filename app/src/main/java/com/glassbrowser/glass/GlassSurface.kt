package com.glassbrowser.glass

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

@Composable
fun rememberGlassTier(
    forced: GlassTier? = null,
): GlassTier {
    val context = LocalContext.current
    return remember(forced) { GlassTier.detect(context, forced) }
}

fun Modifier.glassSurface(
    tier: GlassTier,
    hazeState: HazeState,
    shape: Shape,
    blurRadius: Dp = 24.dp,
    tint: Color = Color(0xFF101418).copy(alpha = 0.28f),
): Modifier = this
    .clip(shape)
    .then(
        if (tier.supportsRealTimeBlur) {
            val radiusPx = (if (tier == GlassTier.Full) blurRadius else blurRadius / 2).value * 2f
            Modifier.graphicsLayer {
                renderEffect = RenderEffect.createBlurEffect(
                    radiusPx,
                    radiusPx,
                    Shader.TileMode.CLAMP,
                ).asComposeRenderEffect()
            }
        } else {
            Modifier
        }
    )
    .background(
        when (tier) {
            GlassTier.Full -> tint.copy(alpha = tint.alpha * 0.6f)
            GlassTier.Reduced -> tint
            GlassTier.Scrim -> tint.copy(alpha = 0.42f)
        }
    )
    .border(
        width = 0.8.dp,
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.35f),
            0.5f to Color.White.copy(alpha = 0.08f),
            1f to Color.White.copy(alpha = 0.16f),
        ),
        shape = shape,
    )
