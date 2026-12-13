package me.rerere.rikkahub.ui.components.ui

import android.content.ClipData
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.ArrowDown01
import me.rerere.hugeicons.stroke.ArrowUp01
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Copy01
import me.rerere.hugeicons.stroke.Delete01
import me.rerere.rikkahub.R
import me.rerere.rikkahub.Screen
import me.rerere.rikkahub.service.ChatError
import me.rerere.rikkahub.service.ChatErrorKind
import me.rerere.rikkahub.service.ChatErrorSolution
import me.rerere.rikkahub.ui.context.LocalNavController
import kotlin.uuid.Uuid

/** 错误类型对应的一句说明；[ChatErrorKind.Unknown] 没有说明，只显示原始信息 */
@StringRes
fun ChatErrorKind.descriptionRes(): Int? = when (this) {
    ChatErrorKind.Auth -> R.string.chat_error_kind_auth
    ChatErrorKind.ModelNotFound -> R.string.chat_error_kind_model_not_found
    ChatErrorKind.RateLimit -> R.string.chat_error_kind_rate_limit
    ChatErrorKind.ProviderOutage -> R.string.chat_error_kind_provider_outage
    ChatErrorKind.Network -> R.string.chat_error_kind_network
    ChatErrorKind.Timeout -> R.string.chat_error_kind_timeout
    ChatErrorKind.EmptyResponse -> R.string.chat_error_kind_empty_response
    ChatErrorKind.Unknown -> null
}

@Composable
fun ErrorCardsDisplay(
    errors: List<ChatError>,
    onDismissError: (Uuid) -> Unit,
    onClearAllErrors: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryError: (ChatError) -> Unit = {},
    onOpenProviderSettings: () -> Unit = {},
    retryEnabled: Boolean = true,
) {
    // 错误不再自动消失，限制整体高度，多张卡片或展开详情时在内部滚动，不把消息列表整个盖住
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.5f).dp
    AnimatedVisibility(
        visible = errors.isNotEmpty(),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState())
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            // 清除全部按钮（当有多个错误时显示）
            if (errors.size > 1) {
                Surface(
                    onClick = onClearAllErrors,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = HugeIcons.Delete01,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = stringResource(R.string.chat_page_clear_all_errors),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }

            // 错误卡片列表
            errors.forEach { error ->
                ErrorCard(
                    error = error,
                    onDismiss = { onDismissError(error.id) },
                    onRetry = { onRetryError(error) },
                    onOpenProviderSettings = onOpenProviderSettings,
                    retryEnabled = retryEnabled,
                )
            }
        }
    }
}

@Composable
fun ErrorCard(
    error: ChatError,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    onOpenProviderSettings: () -> Unit = {},
    retryEnabled: Boolean = true,
) {
    val navController = LocalNavController.current
    val contentColor = MaterialTheme.colorScheme.onErrorContainer
    val rawMessage = error.error.message?.takeIf { it.isNotBlank() } ?: error.error.javaClass.simpleName
    val description = error.kind.descriptionRes()?.let { stringResource(it) }
    val showProviderSettings = error.kind == ChatErrorKind.Auth && error.conversationId != null
    val showFastModelSettings = error.solution == ChatErrorSolution.CheckFastModelSettings

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (error.title != null) {
                        Text(
                            text = error.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // 能识别的错误显示一句说明，原始信息收进详情；识别不了时直接显示原始信息
                    Text(
                        text = description ?: rawMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.8f),
                        maxLines = if (description != null) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = HugeIcons.Cancel01,
                        contentDescription = stringResource(R.string.chat_page_dismiss_error),
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            ErrorDetails(
                message = rawMessage,
                contentColor = contentColor,
                modifier = Modifier.padding(end = 8.dp),
            )

            if (error.retryable || showProviderSettings || showFastModelSettings) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (showFastModelSettings) {
                        TextButton(
                            onClick = { navController.navigate(Screen.SettingModels) },
                            colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.chat_page_check_fast_model_settings))
                        }
                    }
                    if (showProviderSettings) {
                        TextButton(
                            onClick = onOpenProviderSettings,
                            colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.chat_error_action_provider_settings))
                        }
                    }
                    if (error.retryable) {
                        FilledTonalButton(
                            onClick = onRetry,
                            enabled = retryEnabled,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.chat_error_action_retry))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 可折叠的原始错误信息，默认收起。展开后限制高度在内部滚动，并提供复制。
 * 只显示异常的 message，不显示堆栈。
 */
@Composable
fun ErrorDetails(
    message: String,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var expanded by rememberSaveable(message) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        TextButton(
            onClick = { expanded = !expanded },
            colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
            contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(
                text = stringResource(
                    if (expanded) R.string.chat_error_hide_details else R.string.chat_error_show_details
                ),
                style = MaterialTheme.typography.labelMedium,
            )
            Icon(
                imageVector = if (expanded) HugeIcons.ArrowUp01 else HugeIcons.ArrowDown01,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(16.dp),
            )
        }
        if (expanded) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = contentColor.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    SelectionContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = contentColor.copy(alpha = 0.9f),
                        )
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Error", message)))
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
                        contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = HugeIcons.Copy01,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.chat_error_copy_details),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
