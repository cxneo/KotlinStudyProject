package org.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.example.project.model.TodoItem

/**
 * Todo 列表面板（TodoListPanel）
 *
 * 桌面应用的核心概念：面板（Panel）而不是页面（Page）
 * =================================================
 *
 * 什么是面板？
 * ==========
 * - 页面（Page）：移动端的概念，通过导航切换，同一时间只显示一个
 * - 面板（Panel）：桌面端的概念，多个面板同时存在于一个窗口内
 *
 * TodoListPanel 的定位：
 * ====================
 * 1. 它是整个应用的"主面板"（Main Panel）
 * 2. 左边是 Sidebar（辅助），右边是 DetailPanel（从属）
 * 3. 它负责显示 Todo 列表，是用户的主要工作区域
 *
 * 面板的职责：
 * ==========
 * 1. 显示过滤后的 Todo 列表
 * 2. 高亮当前选中的 Todo
 * 3. 提供输入框添加新 Todo
 * 4. 响应用户交互（点击、切换状态）
 * 5. 但不直接修改数据，通过回调通知 ViewModel
 *
 * 与原版 TodoScreen 的区别：
 * ========================
 * 原版：一个大 Screen，包含所有内容
 * 升级版：拆分为多个 Panel，每个 Panel 职责单一
 *
 * 为什么要拆分？
 * - 代码更清晰，易于维护
 * - 各面板可以独立优化、测试
 * - 更符合桌面应用的设计思维
 *
 * @param todos 要显示的 Todo 列表（已过滤）
 * @param selectedTodoId 当前选中的 Todo ID（用于高亮）
 * @param onTodoSelected 用户选中 Todo 时的回调
 * @param onTodoToggled 用户切换 Todo 状态时的回调
 * @param onAddTodo 用户添加新 Todo 时的回调
 */
@Composable
fun TodoListPanel(
    todos: List<TodoItem>,
    selectedTodoId: String?,
    onTodoSelected: (String) -> Unit,
    onTodoToggled: (String) -> Unit,
    onAddTodo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    /**
     * 输入框的文本状态
     * 使用 remember 在重组时保持状态
     */
    var inputText by remember { mutableStateOf("") }

    /**
     * 列表面板的整体布局
     * - 垂直排列
     * - 包含标题、输入区、列表区
     */
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        /**
         * 标题区域
         */
        Text(
            text = "📝 Todo 列表",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        /**
         * 输入区域
         * 横向排列：输入框 + 按钮
         */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * 输入框
             */
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("输入新的 Todo...") },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )

            /**
             * 添加按钮
             */
            Button(
                onClick = {
                    onAddTodo(inputText)
                    inputText = "" // 清空输入框
                },
                enabled = inputText.isNotBlank()
            ) {
                Text("添加")
            }
        }

        /**
         * 分隔线
         */
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        /**
         * Todo 列表
         * 使用 LazyColumn 实现高性能滚动列表
         */
        if (todos.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = todos,
                    key = { it.id } // 使用 id 作为 key，优化性能
                ) { todo ->
                    TodoListItem(
                        todo = todo,
                        isSelected = todo.id == selectedTodoId, // 判断是否选中
                        onSelected = { onTodoSelected(todo.id) },
                        onToggled = { onTodoToggled(todo.id) }
                    )
                }
            }
        } else {
            /**
             * 空状态提示
             * 当列表为空时显示
             */
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🎉",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "暂无 Todo",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "快来添加一个吧！",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 单个 Todo 列表项
 *
 * 桌面应用的核心交互：选中态（Selection State）
 * ===========================================
 *
 * 为什么需要选中态？
 * ==============
 * 这是桌面应用与移动应用的重要区别：
 *
 * 移动端：
 * - 点击 → 导航到详情页
 * - 详情页是"新页面"
 * - 返回后不记得之前看的是哪个
 *
 * 桌面端：
 * - 点击 → 高亮该项
 * - 右侧面板显示详情
 * - 选中态持久存在，用户可以清楚看到"当前在看哪个"
 *
 * 视觉反馈：
 * ========
 * - 未选中：普通背景
 * - 选中：高亮背景 + 边框
 * - 用户一眼就能看出当前焦点在哪里
 *
 * 这是桌面应用 UX 的核心：
 * - 清晰的视觉层次
 * - 明确的焦点指示
 * - 多面板间的状态关联
 *
 * @param todo Todo 数据
 * @param isSelected 是否被选中
 * @param onSelected 被选中时的回调
 * @param onToggled 切换完成状态时的回调
 */
@Composable
private fun TodoListItem(
    todo: TodoItem,
    isSelected: Boolean,
    onSelected: () -> Unit,
    onToggled: () -> Unit
) {
    /**
     * 根据是否选中，使用不同的背景色
     * 选中时：使用 primaryContainer（高亮色）
     * 未选中时：使用 surfaceVariant（普通色）
     */
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    /**
     * 列表项的布局
     * - Card 样式
     * - 可点击（选中）
     * - 高亮边框（选中时）
     */
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelected() }, // 点击时选中
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, borderColor)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * 复选框
             * 点击时切换完成状态
             */
            Checkbox(
                checked = todo.completed,
                onCheckedChange = { onToggled() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            /**
             * Todo 标题
             * 已完成：删除线 + 灰色
             * 未完成：正常显示
             */
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (todo.completed) {
                    TextDecoration.LineThrough
                } else {
                    null
                },
                color = if (todo.completed) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                },
                modifier = Modifier.weight(1f)
            )

            /**
             * 选中指示器
             * 只在选中时显示
             */
            if (isSelected) {
                Text(
                    text = "👉",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

/**
 * 设计要点总结：
 * ============
 *
 * 1. 面板级拆分：
 *    - TodoListPanel 是独立的功能单元
 *    - 不是整个应用，只是应用的一部分
 *    - 与其他 Panel（Sidebar、DetailPanel）协同工作
 *
 * 2. 选中态管理：
 *    - 桌面应用的核心特征
 *    - 通过视觉反馈让用户明确知道当前焦点
 *    - 选中态由 ViewModel 管理，多个 Panel 共享
 *
 * 3. 单向数据流：
 *    - Panel 不直接修改数据
 *    - 通过回调通知 ViewModel
 *    - ViewModel 更新状态 → StateFlow → UI 自动更新
 *
 * 4. 职责单一：
 *    - 只负责显示列表和接收交互
 *    - 不关心过滤逻辑（由 ViewModel 处理）
 *    - 不关心详情显示（由 DetailPanel 处理）
 *
 * 5. 性能优化：
 *    - LazyColumn：懒加载，只渲染可见项
 *    - key：帮助 Compose 识别项的变化
 *    - remember：避免不必要的重建
 */

