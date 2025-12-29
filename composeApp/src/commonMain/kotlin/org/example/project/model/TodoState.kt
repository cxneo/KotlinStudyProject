package org.example.project.model

/**
 * Todo 应用的完整状态模型
 *
 * 为什么需要统一的状态模型？
 * ==========================
 * 这是桌面应用状态管理的核心思想：
 * 1. 桌面应用有多个面板，但只有一个"真相源"（Single Source of Truth）
 * 2. 所有 UI 组件都从这个状态读取数据
 * 3. 状态变化时，所有相关 UI 自动更新
 * 4. 避免面板间的状态不一致问题
 *
 * 桌面应用状态的特点：
 * ==================
 * 与移动应用相比，桌面应用的状态更"丰富"：
 *
 * 移动端状态（简单）：
 * - 当前页面的数据
 * - 临时的输入状态
 *
 * 桌面端状态（复杂）：
 * - 数据本身（todos）
 * - 选中态（selectedTodoId）← 桌面应用典型状态
 * - 过滤态（filter）← 桌面应用典型状态
 * - 排序方式、视图模式等（本 Demo 未实现）
 *
 * 为什么"选中态"是桌面应用的核心？
 * ==================================
 * 1. 桌面应用通常有"主从"结构（Master-Detail）
 * 2. 左边列表 + 右边详情，这是桌面 UI 的经典模式
 * 3. "哪一项被选中"这个状态需要被多个面板共享：
 *    - TodoListPanel 需要知道哪个应该高亮
 *    - DetailPanel 需要知道显示哪个的详情
 * 4. 选中态是"长期存在"的，不像移动端那样通过导航实现
 *
 * 为什么"过滤态"是桌面应用的特征？
 * ================================
 * 1. 桌面屏幕大，可以同时显示 Sidebar + 内容区
 * 2. 用户期望快速切换视图，无需页面跳转
 * 3. 过滤条件是"持久的"，切换后保持
 * 4. 这是"状态驱动"而不是"页面驱动"的体现
 */
data class TodoState(
    /**
     * Todo 列表数据
     * 这是应用的核心数据
     */
    val todos: List<TodoItem> = emptyList(),

    /**
     * 当前选中的 Todo ID
     *
     * 桌面应用的核心状态之一：选中态
     * ==============================
     * null = 未选中任何项
     * 非 null = 选中了某一项
     *
     * 这个状态的作用：
     * 1. TodoListPanel 根据它高亮对应行
     * 2. DetailPanel 根据它显示详情
     * 3. 删除、编辑等操作（本 Demo 未实现）也会用到它
     *
     * 为什么移动端不需要这个状态？
     * - 移动端通过"导航"到详情页来表达"选中"
     * - 桌面端在同一个窗口内，通过"状态"来表达"选中"
     */
    val selectedTodoId: String? = null,

    /**
     * 当前的过滤条件
     *
     * 桌面应用的核心状态之二：过滤态
     * ==============================
     * 决定 TodoListPanel 显示哪些 Todo：
     * - ALL: 显示全部
     * - COMPLETED: 只显示已完成
     * - ACTIVE: 只显示未完成
     *
     * 为什么这是桌面应用的特征？
     * - 桌面屏幕大，有空间放 Sidebar
     * - 用户可以快速切换视图，无需离开当前界面
     * - 过滤后，选中态仍然保持（如果选中项仍在过滤结果中）
     *
     * 这体现了桌面应用的思维：
     * - 不是跳转到另一个页面
     * - 而是在同一个窗口内切换"视图过滤器"
     */
    val filter: TodoFilter = TodoFilter.ALL
) {
    /**
     * 计算过滤后的 Todo 列表
     *
     * 为什么这是一个计算属性？
     * =======================
     * 1. 状态驱动：filter 变化 → filteredTodos 自动更新
     * 2. 单一职责：ViewModel 只需要管理状态，不需要手动计算过滤结果
     * 3. UI 层只读取 filteredTodos，保持简洁
     *
     * 这是声明式编程的体现：
     * - 描述"过滤后的列表是什么"
     * - 而不是"如何计算过滤后的列表"
     */
    val filteredTodos: List<TodoItem>
        get() = when (filter) {
            TodoFilter.ALL -> todos
            TodoFilter.COMPLETED -> todos.filter { it.completed }
            TodoFilter.ACTIVE -> todos.filter { !it.completed }
        }

    /**
     * 获取当前选中的 Todo
     *
     * 为什么需要这个计算属性？
     * =======================
     * DetailPanel 需要显示选中 Todo 的详情
     * 通过 selectedTodoId 查找对应的 TodoItem
     * 如果找不到（或未选中），返回 null
     */
    val selectedTodo: TodoItem?
        get() = selectedTodoId?.let { id ->
            todos.find { it.id == id }
        }
}

/**
 * 设计模式总结：
 * ============
 *
 * 1. 单一状态源（Single Source of Truth）
 *    - 所有状态集中在 TodoState
 *    - 所有 UI 从这里读取
 *    - 避免状态分散导致的不一致
 *
 * 2. 不可变性（Immutability）
 *    - 使用 data class + val
 *    - 更新状态时创建新对象（copy）
 *    - 易于追踪状态变化，避免副作用
 *
 * 3. 计算属性（Derived State）
 *    - filteredTodos 和 selectedTodo 都是计算属性
 *    - 不需要手动同步，自动保持最新
 *    - 减少状态冗余
 *
 * 4. 状态驱动 UI（State-Driven UI）
 *    - UI = f(State)
 *    - State 变化 → UI 自动更新
 *    - 这是 Compose 的核心理念
 */

