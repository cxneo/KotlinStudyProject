package org.example.project.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.model.TodoFilter
import org.example.project.model.TodoItem
import org.example.project.model.TodoState
import kotlin.random.Random
import kotlin.random.nextULong

/**
 * Todo 应用的 ViewModel（纯 Kotlin 实现，升级版）
 *
 * 升级内容（方案三：桌面工具型应用）：
 * =================================
 * 原版：只管理 Todo 列表
 * 升级版：管理完整的 TodoState（列表 + 选中态 + 过滤态）
 *
 * 为什么要升级状态模型？
 * ====================
 * 桌面应用的 ViewModel 不仅管理"数据"，还管理"交互状态"：
 * 1. 数据：todos 列表
 * 2. 选中态：selectedTodoId（哪个 Todo 被选中了）
 * 3. 过滤态：filter（当前显示全部/已完成/未完成）
 *
 * 这些状态共同驱动整个 UI：
 * - Sidebar 根据 filter 高亮对应选项
 * - TodoListPanel 根据 filter 显示过滤后的列表，根据 selectedTodoId 高亮选中项
 * - DetailPanel 根据 selectedTodoId 显示详情
 *
 * 为什么仍然是纯 Kotlin？
 * ======================
 * 1. 不依赖 AndroidX ViewModel（Android 专用）
 * 2. 使用 CoroutineScope + StateFlow（跨平台）
 * 3. 所有逻辑都在 commonMain，Android/iOS/Desktop 共享
 *
 * 状态管理原则：
 * ============
 * 1. 单一状态源：所有状态集中在一个 TodoState 对象
 * 2. 不可变性：每次更新都创建新的 State 对象
 * 3. 单向数据流：UI → Intent → ViewModel → State → UI
 */
class TodoViewModel {

    /**
     * 协程作用域
     * - SupervisorJob：父 Job，管理所有协程
     * - Dispatchers.Default：默认调度器（适合所有平台）
     *
     * 注意：Dispatchers.Main 在某些平台需要额外配置
     * - Android：自动可用
     * - iOS：需要主线程包装器
     * - Desktop：需要 Swing 调度器
     * 为了简化，这里使用 Dispatchers.Default
     * StateFlow 的更新会自动在 UI 线程反映
     */
    private val viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * 私有的可变状态
     * 
     * 升级说明：
     * ========
     * 原版：MutableStateFlow<List<TodoItem>>
     * 升级版：MutableStateFlow<TodoState>
     *
     * 为什么改为 TodoState？
     * - 桌面应用需要管理更多状态（选中、过滤）
     * - 统一的状态对象更容易管理
     * - 状态更新是原子的（一次更新所有相关状态）
     */
    private val _state = MutableStateFlow(TodoState())

    /**
     * 公开的只读状态
     * 
     * UI 层订阅这个 StateFlow 来获取最新的应用状态
     * 包括：
     * - state.filteredTodos（过滤后的列表）
     * - state.selectedTodoId（当前选中项）
     * - state.selectedTodo（选中项的详情）
     * - state.filter（当前过滤条件）
     */
    val state: StateFlow<TodoState> = _state.asStateFlow()

    /**
     * 添加新的 Todo
     *
     * @param title Todo 的标题
     *
     * 升级说明：
     * ========
     * 原版：更新 _todos
     * 升级版：更新 _state.todos
     *
     * 实现细节：
     * 1. 使用 viewModelScope.launch 启动协程
     * 2. 生成唯一 ID（使用随机数，跨平台）
     * 3. 创建新的 TodoItem
     * 4. 使用 copy() 更新 State（不可变性原则）
     * 5. StateFlow 更新会自动触发 UI 重组
     */
    fun addTodo(title: String) {
        // 验证输入
        if (title.isBlank()) return

        // 在协程中执行（虽然是内存操作，但保持一致性）
        viewModelScope.launch {
            // 生成唯一 ID
            // 注意：System.currentTimeMillis() 是 JVM 专用的，不跨平台
            // 这里使用纯随机数生成 ID，适用于所有平台
            // 对于生产环境，可以考虑使用 kotlinx-datetime 库
            val newTodo = TodoItem(
                id = Random.nextULong().toString(),
                title = title.trim(),
                completed = false
            )

            // 更新状态：使用 copy() 创建新的 State 对象
            // 添加到列表开头
            _state.value = _state.value.copy(
                todos = listOf(newTodo) + _state.value.todos
            )
        }
    }

    /**
     * 切换 Todo 的完成状态
     *
     * @param todoId 要切换的 Todo 的 ID
     *
     * 升级说明：
     * ========
     * 原版：只更新列表
     * 升级版：更新列表，同时保持其他状态不变
     *
     * 实现细节：
     * 1. 在协程中执行状态更新
     * 2. 使用 map 遍历列表，找到对应 ID 的项
     * 3. 使用 copy() 创建新对象（不可变性原则）
     * 4. 更新整个 State
     */
    fun toggleTodo(todoId: String) {
        viewModelScope.launch {
            // 映射列表：找到目标 Todo 并切换其状态
            val updatedTodos = _state.value.todos.map { todo ->
                if (todo.id == todoId) {
                    // 找到了！使用 copy() 创建新实例，只改变 completed
                    todo.copy(completed = !todo.completed)
                } else {
                    // 不是目标，保持不变
                    todo
                }
            }

            // 更新整个 State
            _state.value = _state.value.copy(todos = updatedTodos)
        }
    }

    /**
     * 选中一个 Todo
     *
     * 这是桌面应用的核心交互之一：选中态管理
     * ======================================
     *
     * 为什么需要这个方法？
     * - 桌面应用通常有"主从"结构（Master-Detail）
     * - 左边列表 + 右边详情
     * - 用户点击列表项 → 选中该项 → 右侧显示详情
     *
     * 与移动端的区别：
     * - 移动端：点击 → 导航到详情页
     * - 桌面端：点击 → 更新选中状态 → 详情面板自动更新
     *
     * 状态驱动 UI：
     * - selectedTodoId 变化
     * - → TodoListPanel 高亮对应行
     * - → DetailPanel 显示对应详情
     * - 一次状态更新，多个面板自动响应
     *
     * @param todoId 要选中的 Todo 的 ID
     */
    fun selectTodo(todoId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(selectedTodoId = todoId)
        }
    }

    /**
     * 设置过滤条件
     *
     * 这是桌面应用的另一个核心交互：视图切换
     * ======================================
     *
     * 为什么需要这个方法？
     * - 桌面屏幕大，可以同时显示 Sidebar + 内容区
     * - 用户在 Sidebar 点击 "全部/已完成/未完成"
     * - 中间的列表区域自动更新显示对应内容
     *
     * 与移动端的区别：
     * - 移动端：通常用 Tab 切换，可能是不同的"页面"
     * - 桌面端：用 Sidebar 切换，是同一窗口的"视图过滤"
     *
     * 状态驱动 UI：
     * - filter 变化
     * - → TodoState.filteredTodos 自动重新计算
     * - → TodoListPanel 自动显示过滤后的列表
     * - → Sidebar 高亮当前选项
     *
     * 注意：
     * - 切换过滤条件不会清除选中态
     * - 如果选中的 Todo 不在过滤结果中，DetailPanel 会显示空状态
     *
     * @param filter 新的过滤条件
     */
    fun setFilter(filter: TodoFilter) {
        viewModelScope.launch {
            _state.value = _state.value.copy(filter = filter)
        }
    }

    /**
     * 清理资源
     *
     * 为什么需要这个方法？
     * ===================
     * 1. AndroidX ViewModel 会自动调用 onCleared()
     * 2. 纯 Kotlin 实现需要手动调用
     * 3. 取消所有协程，避免内存泄漏
     *
     * 注意：在实际使用中，平台层需要在适当时机调用此方法
     * - Android: 在 Activity/Fragment 销毁时
     * - iOS: 在 ViewController 销毁时
     * - Desktop: 在窗口关闭时
     */
    fun onCleared() {
        // 取消所有协程
        viewModelScope.cancel()
    }
}

