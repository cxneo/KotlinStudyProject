package org.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.model.TodoItem

/**
 * 详情面板（DetailPanel）
 *
 * 桌面应用的经典模式：Master-Detail（主从结构）
 * ==============================================
 *
 * 什么是 Master-Detail？
 * ====================
 * - Master（主）：左边的列表，显示所有项目
 * - Detail（从）：右边的详情，显示选中项的详细信息
 *
 * 这是桌面应用（尤其是工具型应用）的标准 UI 模式：
 * - 邮件客户端：左边邮件列表 + 右边邮件内容
 * - 文件管理器：左边文件列表 + 右边文件预览
 * - IDE：左边文件树 + 右边代码编辑器
 * - 音乐播放器：左边歌曲列表 + 右边专辑信息
 *
 * 为什么移动端不常用？
 * ==================
 * - 移动端屏幕小，放不下两个面板
 * - 移动端用"页面导航"代替"面板切换"
 * - 点击列表 → 跳转到详情页
 *
 * 为什么桌面端常用？
 * ================
 * - 桌面屏幕大，可以同时显示多个面板
 * - 不需要跳转，信息一览无余
 * - 提高操作效率，减少上下文切换
 *
 * DetailPanel 的职责：
 * ==================
 * 1. 显示当前选中 Todo 的详细信息
 * 2. 如果没有选中项，显示提示信息
 * 3. 只读展示，不提供编辑功能（本 Demo 为了简化）
 * 4. 未来可以扩展：编辑、删除、添加备注等
 *
 * 状态驱动：
 * ========
 * - selectedTodo 由父组件（通过 ViewModel）传入
 * - selectedTodo 变化 → DetailPanel 自动更新
 * - 这是"响应式 UI"的体现
 *
 * @param selectedTodo 当前选中的 Todo（null = 未选中）
 */
@Composable
fun DetailPanel(
    selectedTodo: TodoItem?,
    modifier: Modifier = Modifier
) {
    /**
     * 详情面板的整体布局
     * - 固定宽度（300dp）
     * - 背景色区分
     */
    Column(
        modifier = modifier
            .width(300.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        /**
         * 标题
         */
        Text(
            text = "📋 详情",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        /**
         * 分隔线
         */
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        /**
         * 根据是否有选中项，显示不同内容
         */
        if (selectedTodo != null) {
            /**
             * 显示选中 Todo 的详情
             */
            TodoDetailContent(todo = selectedTodo)
        } else {
            /**
             * 显示空状态提示
             * 引导用户点击列表项
             */
            EmptyDetailState()
        }
    }
}

/**
 * Todo 详情内容
 *
 * 展示选中 Todo 的所有信息
 * 使用卡片布局，层次分明
 *
 * @param todo 要显示的 Todo
 */
@Composable
private fun TodoDetailContent(todo: TodoItem) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        /**
         * 标题卡片
         */
        DetailCard(
            title = "标题",
            content = {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )

        /**
         * 状态卡片
         */
        DetailCard(
            title = "状态",
            content = {
                /**
                 * 状态徽章
                 * 已完成：绿色
                 * 未完成：橙色
                 */
                val statusColor = if (todo.completed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiary
                }

                val statusText = if (todo.completed) {
                    "✅ 已完成"
                } else {
                    "⏳ 未完成"
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = statusColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        )

        /**
         * ID 卡片
         * 显示 Todo 的唯一标识符
         * 主要用于调试和学习目的
         */
        DetailCard(
            title = "ID",
            content = {
                Text(
                    text = todo.id,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        )

        /**
         * 提示信息
         */
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "💡 提示：点击左侧列表可以查看其他 Todo 的详情",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

/**
 * 详情卡片组件
 *
 * 用于展示一项详情信息
 * 包含标题和内容两部分
 *
 * @param title 卡片标题
 * @param content 卡片内容（Composable）
 */
@Composable
private fun DetailCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            /**
             * 卡片标题
             */
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            /**
             * 卡片内容
             */
            content()
        }
    }
}

/**
 * 空状态
 *
 * 当没有选中任何 Todo 时显示
 * 引导用户进行下一步操作
 */
@Composable
private fun EmptyDetailState() {
    /**
     * 居中显示提示信息
     */
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            /**
             * 图标
             */
            Text(
                text = "👈",
                style = MaterialTheme.typography.displayLarge
            )

            /**
             * 提示文字
             */
            Text(
                text = "选择一个 Todo",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "点击左侧列表中的任意项\n查看详细信息",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * 设计要点总结：
 * ============
 *
 * 1. Master-Detail 模式：
 *    - 左边列表（Master）+ 右边详情（Detail）
 *    - 桌面应用的经典 UI 模式
 *    - 提高信息密度和操作效率
 *
 * 2. 空状态设计：
 *    - 当没有选中项时，不是空白
 *    - 而是显示友好的提示信息
 *    - 引导用户进行下一步操作
 *
 * 3. 状态驱动：
 *    - DetailPanel 不持有状态
 *    - 完全由 selectedTodo 参数驱动
 *    - selectedTodo 变化 → UI 自动更新
 *
 * 4. 可扩展性：
 *    - 当前只显示基本信息
 *    - 未来可以轻松添加：
 *      a) 编辑按钮
 *      b) 删除按钮
 *      c) 创建时间、修改时间
 *      d) 标签、优先级等
 *    - 不需要修改架构，只需添加更多卡片
 *
 * 5. 视觉层次：
 *    - 使用卡片区分不同信息
 *    - 标题 + 内容的结构清晰
 *    - 颜色和字体大小营造层次感
 *
 * 6. 桌面应用的思维：
 *    - 不是"另一个页面"
 *    - 而是"窗口内的另一个面板"
 *    - 多个面板协同工作，共享状态
 *    - 这是桌面 UI 设计的核心理念
 */

