package org.example.project.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.viewmodel.TodoViewModel

/**
 * 跨平台 Todo 主界面（升级版：桌面工具型多分区布局）
 *
 * 架构升级说明：
 * ============
 * 原版：单一大 Screen，所有内容在一起
 * 升级版：多面板布局，拆分为 Sidebar | TodoListPanel | DetailPanel
 *
 * 为什么要升级？
 * ============
 * 1. 体现桌面应用的设计思维
 * 2. 不是"放大的手机应用"
 * 3. 而是真正的"桌面工具型应用"
 *
 * 桌面应用的核心特征：
 * ==================
 * 1. 多面板布局：一个窗口内同时显示多个功能区
 * 2. 选中态：清晰标识当前焦点
 * 3. 过滤态：快速切换视图，无需页面跳转
 * 4. Master-Detail：主列表 + 详情面板
 *
 * 响应式设计：
 * ==========
 * 小屏（手机）：只显示列表面板
 * 大屏（桌面/平板）：显示三分区布局
 *
 * 为什么这个 UI 仍然完全跨平台？
 * ============================
 * 1. 使用 BoxWithConstraints 进行响应式布局
 * 2. 不使用平台判断（如 isDesktop）
 * 3. 根据屏幕宽度自动适配
 * 4. Android、iOS、Desktop 使用完全相同的代码
 *
 * 这是"响应式布局"而不是"平台分支"：
 * - 响应式：根据窗口大小调整布局
 * - 平台分支：根据平台写不同代码
 *
 * @param viewModel Todo 的 ViewModel
 */
@Composable
fun TodoScreen(viewModel: TodoViewModel) {
    /**
     * collectAsState() 收集 ViewModel 的状态
     * 
     * 升级说明：
     * ========
     * 原版：收集 todos（列表）
     * 升级版：收集 state（完整状态，包括列表、选中、过滤）
     *
     * state 包含：
     * - todos：所有 Todo 列表
     * - filteredTodos：过滤后的列表（计算属性）
     * - selectedTodoId：当前选中的 ID
     * - selectedTodo：当前选中的 Todo 对象（计算属性）
     * - filter：当前过滤条件
     */
    val state by viewModel.state.collectAsState()

    /**
     * 响应式布局：根据屏幕宽度自动适配
     * 
     * BoxWithConstraints：获取父容器的尺寸约束
     * - maxWidth：父容器的最大宽度
     * - 根据宽度判断使用哪种布局
     *
     * 为什么不用平台判断（if isDesktop）？
     * ===================================
     * 1. 平台判断是"硬编码"，不灵活
     * 2. Android 平板、iPad 也需要大屏布局
     * 3. Desktop 窗口可以缩小，也需要小屏布局
     * 4. 响应式设计是根据"实际可用空间"而不是"平台类型"
     *
     * 这是现代 UI 设计的核心理念：
     * - 内容适应容器
     * - 而不是硬编码平台
     */
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        /**
         * 阈值：800dp
         * 小于 800dp：手机布局（只显示列表）
         * 大于等于 800dp：桌面布局（三分区）
         *
         * 为什么是 800dp？
         * - 这是经验值，适合大多数场景
         * - 可以根据实际需求调整
         * - dp 是密度无关像素，跨平台一致
         */
        if (maxWidth < 800.dp) {
            /**
             * 小屏布局（移动端）
             * 只显示 TodoListPanel
             */
            MobileLayout(
                state = state,
                onTodoSelected = { viewModel.selectTodo(it) },
                onTodoToggled = { viewModel.toggleTodo(it) },
                onAddTodo = { viewModel.addTodo(it) }
            )
        } else {
            /**
             * 大屏布局（桌面端）
             * 显示三分区：Sidebar | TodoListPanel | DetailPanel
             */
            DesktopLayout(
                state = state,
                onFilterSelected = { viewModel.setFilter(it) },
                onTodoSelected = { viewModel.selectTodo(it) },
                onTodoToggled = { viewModel.toggleTodo(it) },
                onAddTodo = { viewModel.addTodo(it) }
            )
        }
    }
}

/**
 * 移动端布局
 *
 * 小屏幕时使用此布局
 * 只显示 TodoListPanel，省略 Sidebar 和 DetailPanel
 *
 * 为什么省略其他面板？
 * ==================
 * 1. 屏幕空间有限，放不下三个面板
 * 2. 移动端用户习惯单一焦点
 * 3. 可以通过其他方式（如抽屉、底部菜单）访问过滤功能
 *
 * 注意：这不是"平台分支"，而是"响应式适配"
 * - Android 手机：小屏，使用此布局
 * - Android 平板：大屏，使用桌面布局
 * - Desktop 小窗口：使用此布局
 * - Desktop 大窗口：使用桌面布局
 */
@Composable
private fun MobileLayout(
    state: org.example.project.model.TodoState,
    onTodoSelected: (String) -> Unit,
    onTodoToggled: (String) -> Unit,
    onAddTodo: (String) -> Unit
) {
    TodoListPanel(
        todos = state.filteredTodos, // 使用过滤后的列表
        selectedTodoId = state.selectedTodoId,
        onTodoSelected = onTodoSelected,
        onTodoToggled = onTodoToggled,
        onAddTodo = onAddTodo,
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * 桌面端布局
 *
 * 大屏幕时使用此布局
 * 三分区结构：Sidebar | TodoListPanel | DetailPanel
 *
 * 布局说明：
 * ========
 * ┌──────────┬──────────────┬──────────┐
 * │ Sidebar  │ TodoList     │ Detail   │
 * │ 200dp    │ weight(1f)   │ 300dp    │
 * └──────────┴──────────────┴──────────┘
 *
 * 为什么这样布局？
 * ==============
 * 1. Sidebar：固定宽度（200dp），左侧导航
 * 2. TodoListPanel：弹性宽度（weight），主要工作区
 * 3. DetailPanel：固定宽度（300dp），辅助信息
 *
 * 这是桌面应用的经典布局模式：
 * - 左：导航/过滤
 * - 中：主内容
 * - 右：详情/属性
 *
 * 为什么用 Row 而不是 Column？
 * ========================
 * - Row：水平排列，适合宽屏
 * - Column：垂直排列，适合竖屏
 * - 桌面应用通常是横屏，使用 Row
 *
 * VerticalDivider：分隔线
 * ====================
 * - 视觉上分隔各面板
 * - 让布局层次更清晰
 */
@Composable
private fun DesktopLayout(
    state: org.example.project.model.TodoState,
    onFilterSelected: (org.example.project.model.TodoFilter) -> Unit,
    onTodoSelected: (String) -> Unit,
    onTodoToggled: (String) -> Unit,
    onAddTodo: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        /**
         * 左：Sidebar（过滤面板）
         * 固定宽度 200dp
         */
        Sidebar(
            currentFilter = state.filter,
            onFilterSelected = onFilterSelected
        )

        /**
         * 分隔线
         */
        VerticalDivider()

        /**
         * 中：TodoListPanel（主面板）
         * 弹性宽度，占据剩余空间
         */
        TodoListPanel(
            todos = state.filteredTodos, // 使用过滤后的列表
            selectedTodoId = state.selectedTodoId,
            onTodoSelected = onTodoSelected,
            onTodoToggled = onTodoToggled,
            onAddTodo = onAddTodo,
            modifier = Modifier.weight(1f) // 占据剩余空间
        )

        /**
         * 分隔线
         */
        VerticalDivider()

        /**
         * 右：DetailPanel（详情面板）
         * 固定宽度 300dp
         */
        DetailPanel(
            selectedTodo = state.selectedTodo // 使用计算属性
        )
    }
}

/**
 * 设计要点总结：
 * ============
 *
 * 1. 响应式布局（Responsive Layout）：
 *    - 不是"平台分支"，而是"尺寸适配"
 *    - 使用 BoxWithConstraints 获取实际宽度
 *    - 根据宽度动态切换布局
 *    - 一份代码，自动适配所有场景
 *
 * 2. 面板化设计（Panel-based Design）：
 *    - 不是"页面"，而是"面板"
 *    - 多个面板同时存在于一个窗口
 *    - 各面板职责单一，组合使用
 *    - 这是桌面应用的核心思维
 *
 * 3. 状态驱动（State-Driven）：
 *    - 所有面板共享同一个 State
 *    - State 变化 → 所有面板自动更新
 *    - Sidebar 切换过滤 → TodoListPanel 自动过滤
 *    - TodoListPanel 选中 → DetailPanel 自动显示
 *
 * 4. 单向数据流（Unidirectional Data Flow）：
 *    - UI → 回调 → ViewModel → State → UI
 *    - 数据流向清晰，易于调试和维护
 *
 * 5. 组件化（Component-based）：
 *    - Sidebar、TodoListPanel、DetailPanel 都是独立组件
 *    - 可复用、可测试、可维护
 *    - 修改一个组件不影响其他组件
 *
 * 6. 跨平台（Cross-platform）：
 *    - 所有代码在 commonMain
 *    - Android、iOS、Desktop 使用完全相同的代码
 *    - 响应式适配而不是平台判断
 *    - 真正的"一次编写，到处运行"
 *
 * 7. 桌面应用的思维：
 *    - 不是"放大的手机应用"
 *    - 而是"利用大屏优势的工具型应用"
 *    - 多面板、选中态、过滤态
 *    - 信息密度更高，操作效率更高
 */

