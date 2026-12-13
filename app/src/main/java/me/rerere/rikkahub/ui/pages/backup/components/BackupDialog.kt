package me.rerere.rikkahub.ui.pages.backup.components

import android.content.Context
import android.content.Intent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import me.rerere.rikkahub.R
import me.rerere.ui.components.RikkaConfirmDialog
import kotlin.system.exitProcess

@Composable
fun BackupDialog() {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.backup_page_restart_app)) },
        text = { Text(stringResource(R.string.backup_page_restart_desc)) },
        confirmButton = {
            Button(
                onClick = {
                    relaunchApp(context)
                }
            ) {
                Text(stringResource(R.string.backup_page_restart_app))
            }
        },
    )
}

// 恢复后数据库和设置都换了，直接重开进程最省事：先排一个新任务的启动，再结束当前进程
private fun relaunchApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }
    exitProcess(0)
}

/** 从云端备份恢复前的确认，文案与本地导入备份一致 */
@Composable
internal fun RestoreBackupConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    RikkaConfirmDialog(
        show = true,
        title = stringResource(R.string.backup_page_restore),
        confirmText = stringResource(R.string.backup_page_restore_now),
        dismissText = stringResource(R.string.cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        text = { Text(stringResource(R.string.backup_page_import_overwrite_confirm)) },
    )
}

/** 删除云端备份文件前的确认 */
@Composable
internal fun DeleteRemoteBackupConfirmDialog(
    fileName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    RikkaConfirmDialog(
        show = true,
        title = stringResource(R.string.confirm_delete),
        confirmText = stringResource(R.string.delete),
        dismissText = stringResource(R.string.cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        text = { Text(stringResource(R.string.backup_page_delete_remote_confirm, fileName)) },
    )
}
