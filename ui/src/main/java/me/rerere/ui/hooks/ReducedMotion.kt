package me.rerere.ui.hooks

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * 系统是否要求减少动态效果：开发者选项或无障碍里把“动画时长缩放”关掉时
 * （Settings.Global.ANIMATOR_DURATION_SCALE 为 0）返回 true。
 *
 * 用来停掉无限循环的装饰性动画（呼吸、旋转、流光、背景流动等），改为显示静止的一帧。
 * Material 自带的加载指示器不需要处理。每个组合作用域只读一次系统设置，不轮询；
 * 用户改了设置后，页面重新进入组合时生效。
 *
 * 放在 ui 模块，ui 模块自己的组件（如 DotLoading）和 app 模块共用同一个判断。
 */
@Composable
fun rememberReducedMotion(): Boolean {
    if (LocalInspectionMode.current) return false
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}
