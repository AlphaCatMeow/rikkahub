package me.rerere.rikkahub.ui.hooks

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import me.rerere.ui.hooks.rememberReducedMotion
import kotlin.math.roundToInt

/**
 * 头像形状：加载中是旋转的饼干形，空闲时是圆形。
 *
 * 只有加载中才创建无限动画；空闲的头像（屏幕上的绝大多数）不再每帧重组。
 * 系统关掉动画时，加载中显示不转的饼干形。
 */
@Composable
fun rememberAvatarShape(loading: Boolean): Shape {
    if (!loading) return CircleShape
    if (rememberReducedMotion()) return MaterialShapes.Cookie6Sided.toShape(0)
    return rememberRotatingCookieShape()
}

@Composable
private fun rememberRotatingCookieShape(): Shape {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_loading")
    val rotateAngle = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3000,
                easing = LinearEasing
            ),
        ),
        label = "avatar_loading_rotation",
    )
    return MaterialShapes.Cookie6Sided.toShape(rotateAngle.value.roundToInt())
}
