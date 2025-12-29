package org.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.example.project.model.TodoFilter

/**
 * 侧边栏组件（Sidebar）
 *
 * 桌面应用的典型 UI 模式：Sidebar
 * ==============================
 * 这是桌面应用（尤其是工具型应用）的经典 UI 模式：
 * 1. 左侧固定的导航/过滤区域
 * 2. 不会消失，始终可见
 * 3. 用于快速切换视图或功能
 *
 * 为什么不是 Tab 或 BottomBar？
 * ==========================
 * - Tab：通常用于顶部，适合少量选项
 * - BottomBar：移动端专用，桌面应用很少用
 * - Sidebar：桌面应用的标准，可以容纳更多选项，易于扩展
 *
 * 职责说明：
 * ========
 * Sidebar 只负责"展示"和"触发回调"：
 * 1. 展示当前的过滤选项（ALL / COMPLETED / ACTIVE）
 * 2. 高亮当前选中的过滤条件
 * 3. 用户点击时，通过回调通知外部（ViewModel）
 * 4. 不直接修改数据，保持单向数据流
 *
 * 这体现了组件化原则：
 * - Sidebar 是"纯展示组件"（Presentational Component）
 * - 不关心业务逻辑，只关心如何展示
 * - 易于复用和测试
 *
 * @param currentFilter 当前的过滤条件（用于高亮）
 * @param onFilterSelected 用户选择过滤条件时的回调
 */
@Composable
fun Sidebar(
    currentFilter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    /**
     * Sidebar 的整体布局
     * - 垂直排列（Column）
     * - 固定宽度（200dp）
     * - 背景色区分
     */
    Column(
        modifier = modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        /**
         * 标题
         */
        Text(
            text = "筛选",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        /**
         * 过滤选项列表
         * 遍历所有 TodoFilter 枚举值，为每个创建一个选项
         */
        TodoFilter.entries.forEach { filter ->
            FilterOption(
                label = when (filter) {
                    TodoFilter.ALL -> "全部"
                    TodoFilter.ACTIVE -> "未完成"
                    TodoFilter.COMPLETED -> "已完成"
                },
                isSelected = filter == currentFilter,
                onClick = { onFilterSelected(filter) }
            )
        }

        /**
         * 分隔线和说明
         */
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "💡 提示：点击选项切换视图",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

/**
 * 单个过滤选项
 *
 * 为什么要单独抽取这个 Composable？
 * ===============================
 * 1. 代码复用：三个选项使用相同的样式
 * 2. 易于维护：修改样式只需改一处
 * 3. 性能优化：只重组变化的选项
 *
 * 交互说明：
 * ========
 * - 未选中：普通背景，普通文字
 * - 选中：高亮背景，加粗文字
 * - 可点击：鼠标悬停时有视觉反馈
 *
 * @param label 选项的显示文本
 * @param isSelected 是否被选中
 * @param onClick 点击回调
 */
@Composable
private fun FilterOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    /**
     * 选项的背景色和文字颜色
     * 根据是否选中使用不同的配色
     */
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    /**
     * 选项的布局
     * - 圆角矩形背景
     * - 可点击
     * - 内边距
     */
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = if (isSelected) {
                MaterialTheme.typography.bodyLarge.copy(
                    // 选中时文字加粗
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodyLarge
            },
            color = textColor
        )
    }
}

/**
 * 设计要点总结：
 * ============
 *
 * 1. 单一职责：
 *    - Sidebar 只负责显示和接收用户输入
 *    - 不包含业务逻辑
 *    - 通过回调与外部通信
 *
 * 2. 状态提升（State Hoisting）：
 *    - currentFilter 由父组件传入
 *    - onFilterSelected 由父组件提供
 *    - Sidebar 自己不持有状态
 *    - 这使得 Sidebar 可复用、可测试
 *
 * 3. 声明式 UI：
 *    - 描述"Sidebar 应该长什么样"
 *    - 而不是"如何改变 Sidebar"
 *    - 状态变化时，Compose 自动重组
 *
 * 4. 桌面应用的 UX：
 *    - 固定宽度，不遮挡内容
 *    - 清晰的视觉层次（标题、选项、提示）
 *    - 明确的选中状态反馈
 *
 * 5. 可扩展性：
 *    - 如果将来要添加更多过滤条件，只需：
 *      a) 在 TodoFilter 枚举中添加
 *      b) Sidebar 会自动渲染新选项
 *    - 这是"数据驱动 UI"的优势
 */

