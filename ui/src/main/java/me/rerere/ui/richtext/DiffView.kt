package me.rerere.ui.richtext

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.res.stringResource
import me.rerere.ui.R

/**
 * 增删行的文字颜色。默认值按当前底色深浅取浅色/深色两套，
 * 在 surfaceContainerLow 和加了 12% 同色底纹的行上都不低于 4.5:1。
 * app 模块里调用时传 extendColors 里对应的颜色，跟随主题。
 */
object DiffViewDefaults {
    @Composable
    fun addedColor(): Color = if (isDarkSurface()) Color(0xFF7EE18B) else Color(0xFF006622)

    @Composable
    fun removedColor(): Color = if (isDarkSurface()) Color(0xFFFBB0A7) else Color(0xFFA1151E)

    @Composable
    private fun isDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f
}

/** unified diff 的增删行数统计 */
data class DiffStats(val additions: Int, val deletions: Int)

fun parseDiffStats(diff: String): DiffStats {
    var additions = 0
    var deletions = 0
    diff.lineSequence().forEach { line ->
        when {
            line.startsWith("+++") || line.startsWith("---") -> {}
            line.startsWith("+") -> additions++
            line.startsWith("-") -> deletions++
        }
    }
    return DiffStats(additions, deletions)
}

/**
 * 渲染 unified diff 文本, 按行前缀着色, 支持横向滚动; 纵向滚动由调用方容器提供
 *
 * @param maxLines 最多渲染的行数, 超出部分折叠为一行提示
 * @param showFileHeader 是否渲染开头的 `---`/`+++` 文件头
 */
@Composable
fun DiffView(
    diff: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    showFileHeader: Boolean = true,
    addedColor: Color = DiffViewDefaults.addedColor(),
    removedColor: Color = DiffViewDefaults.removedColor(),
) {
    val allLines = remember(diff, showFileHeader) {
        val lines = diff.lines()
        if (!showFileHeader && lines.size >= 2 &&
            lines[0].startsWith("---") && lines[1].startsWith("+++")
        ) {
            lines.drop(2)
        } else {
            lines
        }
    }
    val lines = remember(allLines, maxLines) { allLines.take(maxLines) }
    val truncated = allLines.size - lines.size

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .horizontalScroll(rememberScrollState())
            .width(IntrinsicSize.Max)
            .padding(vertical = 4.dp),
    ) {
        lines.fastForEach { line ->
            DiffLine(line, addedColor = addedColor, removedColor = removedColor)
        }
        if (truncated > 0) {
            Text(
                text = stringResource(R.string.diff_view_truncated_lines, truncated),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun DiffLine(line: String, addedColor: Color, removedColor: Color) {
    val (textColor, background) = when {
        line.startsWith("+++") || line.startsWith("---") ->
            MaterialTheme.colorScheme.onSurfaceVariant to Color.Transparent

        line.startsWith("@@") ->
            MaterialTheme.colorScheme.primary to Color.Transparent

        line.startsWith("+") ->
            addedColor to addedColor.copy(alpha = 0.12f)

        line.startsWith("-") ->
            removedColor to removedColor.copy(alpha = 0.12f)

        else ->
            MaterialTheme.colorScheme.onSurface to Color.Transparent
    }
    Text(
        text = line.ifEmpty { " " },
        color = textColor,
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        softWrap = false,
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 8.dp),
    )
}
