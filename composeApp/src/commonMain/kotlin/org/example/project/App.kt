package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import org.example.project.ui.TodoScreen
import org.example.project.viewmodel.TodoViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * 应用程序入口
 *
 * 跨平台的意义在这里体现：
 * ========================
 * 1. 这个文件在 commonMain 中，被所有平台共享
 * 2. Android、iOS、Desktop 都调用这个 App() 函数
 * 3. 平台层只需要：
 *    - Android: setContent { App() }
 *    - iOS: ComposeUIViewController { App() }
 *    - Desktop: application { Window { App() } }
 * 4. 真正的"一次编写，到处运行"
 *
 * 架构层次：
 * =========
 * 平台层（androidMain/iosMain/jvmMain）
 *    ↓ 调用
 * App.kt（commonMain）
 *    ↓ 创建
 * TodoViewModel（commonMain）
 *    ↓ 传递给
 * TodoScreen（commonMain）
 *    ↓ 显示
 * TodoRow（commonMain）
 *
 * 所有核心逻辑都在 commonMain，平台层只是"启动器"
 */
@Composable
@Preview
fun App() {
    /**
     * remember：在重组时保持 ViewModel 实例不变
     *
     * 为什么需要 remember？
     * ====================
     * 1. Compose 函数可能会被多次调用（重组）
     * 2. 不使用 remember 的话，每次重组都会创建新的 ViewModel
     * 3. 这会导致状态丢失
     *
     * 与 AndroidX ViewModel 的区别：
     * ==============================
     * - AndroidX: viewModel() 函数自动处理生命周期
     * - 纯 Kotlin: 我们手动使用 remember
     * - 两者都能保持状态，但纯 Kotlin 更灵活，可以跨平台
     */
    val viewModel = remember { TodoViewModel() }

    /**
     * MaterialTheme：Material Design 3 主题
     * - 提供统一的颜色、字体、形状规范
     * - 在所有平台上保持一致的视觉效果
     * - 支持亮色/暗色模式
     */
    MaterialTheme {
        TodoScreen(viewModel = viewModel)
    }

    /**
     * DisposableEffect：处理清理逻辑
     *
     * 为什么需要这个？
     * ==============
     * 1. 当 App() 被移除时，取消 ViewModel 的协程
     * 2. 避免内存泄漏
     * 3. Unit 作为 key：只在首次组合和最终移除时执行
     */
    DisposableEffect(Unit) {
        onDispose {
            // 清理 ViewModel 资源
            viewModel.onCleared()
        }
    }
}

/**
 * 代码共享率统计：
 * ==============
 *
 * commonMain（共享代码）：
 * - TodoItem.kt
 * - TodoViewModel.kt
 * - TodoScreen.kt
 * - App.kt
 * 总计：~250 行代码
 *
 * 平台特定代码：
 * - MainActivity.kt (Android): ~10 行
 * - main.kt (Desktop): ~10 行
 * - MainViewController.kt (iOS): ~10 行
 * 总计：~30 行代码
 *
 * 共享率：250 / (250 + 30) = 89.3%
 *
 * 这就是 Kotlin Multiplatform 的价值：
 * - 一次开发，三个平台受益
 * - 减少重复代码
 * - 统一的业务逻辑和 UI
 * - 更容易维护和测试
 */