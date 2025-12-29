package org.example.project.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.example.project.model.TodoItem
import org.example.project.viewmodel.TodoViewModel

/**
 * 跨平台 Todo 主界面
 *
 * 为什么这个 UI 可以完全跨平台？
 * ============================
 * 1. Compose Multiplatform 提供了跨平台的 UI 框架
 * 2. 所有的 Composable 函数（Column、Text、Button 等）在所有平台上行为一致
 * 3. 不依赖任何平台特定的 API
 * 4. Android、iOS、Desktop 都使用同样的渲染引擎
 *
 * 这就是 Compose Multiplatform 的核心价值：
 * - 写一次 UI，到处运行
 * - 不是"适配"不同平台，而是真正的"一份代码"
 * - 节省大量开发和维护成本
 *
 * @param viewModel Todo 的 ViewModel
 */
@Composable
fun TodoScreen(viewModel: TodoViewModel) {
    /**
     * collectAsState() 的作用：
     * ========================
     * 1. 将 StateFlow 转换为 Compose State
     * 2. 自动订阅 StateFlow 的更新
     * 3. 当 StateFlow 发出新值时，UI 自动重组（recompose）
     * 4. 这是响应式编程的核心：数据驱动 UI
     *
     * by 关键字：Kotlin 的属性委托
     * - 让我们可以直接使用 todoList，而不是 todoList.value
     */
    val todoList by viewModel.todos.collectAsState()

    /**
     * 输入框的文本状态
     * remember：在重组时保持状态不丢失
     * mutableStateOf：创建可变的 Compose State
     */
    var inputText by remember { mutableStateOf("") }

    // 主布局容器
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        /**
         * 标题
         * 使用 Material 3 的 Typography
         */
        Text(
            text = "🌍 跨平台 Todo App",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        /**
         * 输入区域
         * Row：水平排列 TextField 和 Button
         */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * 输入框
             * TextField 是 Material 3 的文本输入组件
             */
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("输入新的 Todo...") },
                modifier = Modifier
                    .weight(1f) // 占据剩余空间
                    .padding(end = 8.dp),
                singleLine = true // 单行输入
            )

            /**
             * 添加按钮
             * 点击时调用 ViewModel 的 addTodo 方法
             */
            Button(
                onClick = {
                    // 调用 ViewModel 添加 Todo
                    viewModel.addTodo(inputText)
                    // 清空输入框
                    inputText = ""
                },
                // 输入为空时禁用按钮
                enabled = inputText.isNotBlank()
            ) {
                Text("添加")
            }
        }

        /**
         * Todo 列表
         * LazyColumn：懒加载列表，类似 RecyclerView
         * - 只渲染可见的项，性能更好
         * - 自动处理滚动
         */
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            /**
             * items：LazyColumn 的 DSL 函数
             * - 遍历 todoList
             * - 为每个 TodoItem 创建一个 TodoRow
             * - key：用于高效更新，避免不必要的重组
             */
            items(
                items = todoList,
                key = { it.id } // 使用 id 作为 key
            ) { todo ->
                TodoRow(
                    todo = todo,
                    onToggle = { viewModel.toggleTodo(todo.id) }
                )
            }
        }

        /**
         * 提示信息
         * 当列表为空时显示
         */
        if (todoList.isEmpty()) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "暂无 Todo，快来添加一个吧！",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 单个 Todo 项的 UI
 *
 * 为什么要单独抽取这个 Composable？
 * ================================
 * 1. 代码复用和组织
 * 2. 性能优化：只重组变化的项
 * 3. 更清晰的职责分离
 *
 * @param todo Todo 数据
 * @param onToggle 切换完成状态的回调
 */
@Composable
fun TodoRow(
    todo: TodoItem,
    onToggle: () -> Unit
) {
    /**
     * Card：Material 3 的卡片组件
     * - 提供阴影和圆角
     * - 符合 Material Design 规范
     */
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }, // 点击时切换状态
        colors = CardDefaults.cardColors(
            // 根据完成状态改变背景色
            containerColor = if (todo.completed) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * 复选框
             * Checkbox 是 Material 3 的选择组件
             */
            Checkbox(
                checked = todo.completed,
                onCheckedChange = { onToggle() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            /**
             * Todo 标题
             * 完成的 Todo 显示删除线
             */
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                // 已完成：删除线 + 灰色
                textDecoration = if (todo.completed) {
                    TextDecoration.LineThrough
                } else {
                    null
                },
                color = if (todo.completed) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * 关键技术点总结：
 * ==============
 *
 * 1. 状态管理：
 *    - StateFlow（ViewModel） → collectAsState() → Compose State
 *    - 单向数据流：数据变化 → UI 自动更新
 *
 * 2. 为什么是跨平台的：
 *    - 所有组件都是 Compose Multiplatform 提供的
 *    - 没有使用任何平台特定的 API
 *    - Android、iOS、Desktop 使用完全相同的代码
 *
 * 3. 协程与 UI：
 *    - collectAsState() 自动处理协程和 UI 线程
 *    - 开发者不需要手动管理线程切换
 *
 * 4. 性能优化：
 *    - LazyColumn：懒加载，只渲染可见项
 *    - key：帮助 Compose 识别项的变化
 *    - remember：避免不必要的重建
 *
 * 5. 声明式 UI：
 *    - 描述"UI 应该是什么样"，而不是"如何改变 UI"
 *    - Compose 自动计算最小的更新范围
 */

