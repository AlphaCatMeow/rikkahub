package me.rerere.rikkahub.ui.components.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import me.rerere.rikkahub.R
import me.rerere.ui.components.RikkaConfirmDialog

/**
 * 编辑页有没保存的修改时，返回前弹出的确认框。
 *
 * 页面自己判断内容和上次保存（或加载）的是否不同；不同时把系统返回和顶栏返回都改成打开这个对话框，
 * 相同时照常返回。
 *
 * @param onDiscard 用户选择放弃修改，页面在这里执行原本的返回动作
 * @param onDismiss 用户选择继续编辑，或点了对话框外面
 */
@Composable
fun DiscardChangesDialog(
    show: Boolean,
    onDiscard: () -> Unit,
    onDismiss: () -> Unit,
) {
    RikkaConfirmDialog(
        show = show,
        title = stringResource(R.string.discard_changes_title),
        confirmText = stringResource(R.string.discard_changes_discard),
        dismissText = stringResource(R.string.discard_changes_keep_editing),
        onConfirm = onDiscard,
        onDismiss = onDismiss,
        text = { Text(stringResource(R.string.discard_changes_message)) },
    )
}
