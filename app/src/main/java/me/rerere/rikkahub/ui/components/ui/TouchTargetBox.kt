package me.rerere.rikkahub.ui.components.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 外观小、可点区域够大的按钮容器。
 *
 * 可见部分是 [visualSize] 大小的 [shape]（按压水波纹也只画在这里），
 * 外层 [targetSize]（默认 48dp）整块都能点。用在不想改外观、但原本小于 48dp 的按钮上。
 * [content] 里的 Icon 的 contentDescription 会合并到这个按钮上。
 * 叠在图片角上时用 [visualAlignment] + [visualPadding] 让可见部分贴角，位置和原来一样。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TouchTargetBox(
    onClick: () -> Unit,
    visualSize: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    shape: Shape = CircleShape,
    targetSize: Dp = MinTouchTargetSize,
    role: Role = Role.Button,
    visualAlignment: Alignment = Alignment.Center,
    visualPadding: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(maxOf(targetSize, visualSize + visualPadding * 2))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClickLabel = onClickLabel,
                role = role,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick,
                onClick = onClick,
            ),
        contentAlignment = visualAlignment,
    ) {
        Box(
            modifier = Modifier
                .padding(visualPadding)
                .size(visualSize)
                .clip(shape)
                .indication(interactionSource, ripple()),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

val MinTouchTargetSize = 48.dp
