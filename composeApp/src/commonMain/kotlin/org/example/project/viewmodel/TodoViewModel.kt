package org.example.project.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.model.TodoItem
import kotlin.random.Random
import kotlin.random.nextULong

/**
 * Todo 应用的 ViewModel（纯 Kotlin 实现）
 *
 * 为什么不使用 AndroidX ViewModel？
 * ================================
 * 1. AndroidX ViewModel 是 Android 平台专属的库
 * 2. 我们需要在 iOS 和 Desktop 上也能运行
 * 3. 纯 Kotlin 实现可以跨所有平台工作
 *
 * 生命周期管理：
 * - 使用 CoroutineScope 手动管理协程生命周期
 * - 使用 SupervisorJob：一个子协程失败不会影响其他协程
 * - 调用 onCleared() 取消所有协程，避免内存泄漏
 *
 * StateFlow 说明：
 * ===============
 * StateFlow 是 Kotlin 的响应式状态容器
 * - 类似 LiveData，但是跨平台的
 * - 始终有一个当前值（hot flow）
 * - UI 可以通过 collectAsState() 自动订阅更新
 *
 * 使用协程的原因：
 * ==============
 * 1. 即使现在只是内存操作，使用协程也是好习惯
 * 2. 为将来添加网络请求、数据库操作等异步任务做准备
 * 3. 确保状态更新在正确的线程上执行
 * 4. Dispatchers.Main.immediate：在主线程立即执行（UI 安全）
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
     * MutableStateFlow：可以被修改的状态流
     */
    private val _todos = MutableStateFlow<List<TodoItem>>(emptyList())

    /**
     * 公开的只读状态
     * StateFlow：只能读取，不能修改（封装性）
     * UI 层订阅这个 Flow 来获取最新的 Todo 列表
     */
    val todos: StateFlow<List<TodoItem>> = _todos.asStateFlow()

    /**
     * 添加新的 Todo
     *
     * @param title Todo 的标题
     *
     * 实现细节：
     * 1. 使用 viewModelScope.launch 启动协程
     * 2. 生成唯一 ID（使用 UUID）
     * 3. 创建新的 TodoItem
     * 4. 更新 StateFlow（添加到列表开头）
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

            // 更新状态：添加到列表开头
            // _todos.value 获取当前值
            // listOf(newTodo) + _todos.value 创建新列表
            _todos.value = listOf(newTodo) + _todos.value
        }
    }

    /**
     * 切换 Todo 的完成状态
     *
     * @param todoId 要切换的 Todo 的 ID
     *
     * 实现细节：
     * 1. 在协程中执行状态更新
     * 2. 使用 map 遍历列表，找到对应 ID 的项
     * 3. 使用 copy() 创建新对象（不可变性原则）
     * 4. 更新 StateFlow
     */
    fun toggleTodo(todoId: String) {
        viewModelScope.launch {
            // 映射列表：找到目标 Todo 并切换其状态
            _todos.value = _todos.value.map { todo ->
                if (todo.id == todoId) {
                    // 找到了！使用 copy() 创建新实例，只改变 completed
                    todo.copy(completed = !todo.completed)
                } else {
                    // 不是目标，保持不变
                    todo
                }
            }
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

