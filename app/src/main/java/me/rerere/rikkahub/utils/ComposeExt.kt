package me.rerere.rikkahub.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

@Composable
operator fun PaddingValues.plus(other: PaddingValues): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = this.calculateStartPadding(layoutDirection) + other.calculateStartPadding(
            layoutDirection
        ),
        top = this.calculateTopPadding() + other.calculateTopPadding(),
        end = this.calculateEndPadding(layoutDirection) + other.calculateEndPadding(layoutDirection),
        bottom = this.calculateBottomPadding() + other.calculateBottomPadding()
    )
}

// 用于未开启 autoMirror、但在当前语境下有方向含义的图标。
// 注意：HugeIcons 的 ArrowLeft01 / ArrowRight01 等方向箭头在图标库里已经开启 autoMirror，
// Icon 会自动镜像，再套这个修饰符会翻两次、方向反而错。用之前先确认图标本身没有自动镜像
@Composable
fun Modifier.mirrorForRtl(): Modifier =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) scale(scaleX = -1f, scaleY = 1f) else this

/** 设置、表单类页面内容的最大宽度，宽屏上一行字不至于拉得过长 */
val ReadableContentMaxWidth = 840.dp

/**
 * 把页面内容限制在 [ReadableContentMaxWidth] 内并水平居中，窄屏上和 fillMaxWidth 一样。
 * 加在 Scaffold 内容区的容器上：顶栏和 Scaffold 背景不受影响，仍然铺满整个窗口。
 */
fun Modifier.readableContentWidth(): Modifier = this
    .fillMaxWidth()
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = ReadableContentMaxWidth)
    .fillMaxWidth()

fun Color.toCssHex(): String {
    val alpha = (alpha * 255).toInt()
    val red = (red * 255).toInt()
    val green = (green * 255).toInt()
    val blue = (blue * 255).toInt()
    return "#${String.format("%02X%02X%02X%02X", red, green, blue, alpha)}"
}

@Composable
fun Dp.toSp(): TextUnit = with(LocalDensity.current) {
    this@toSp.toSp()
}

@Composable
fun TextUnit.toDp(): Dp = with(LocalDensity.current) {
    // Density.toDp(TextUnit) 仅支持 Sp 单位，Em/Unspecified 会抛 "Only Sp can convert to Px"
    if (this@toDp.isSp) this@toDp.toDp() else 0.dp
}

fun TextFieldState.insertAtCursor(text: String) {
    this.edit {
        insert(selection.start, text)
    }
}
