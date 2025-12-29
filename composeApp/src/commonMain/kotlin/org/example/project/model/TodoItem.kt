package org.example.project.model

/**
 * Todo 数据模型
 *
 * 为什么这个类放在 commonMain？
 * ================================
 * 1. 这是纯数据类，没有平台特定依赖
 * 2. Android、iOS、Desktop 都需要用同样的数据结构
 * 3. 这体现了 Kotlin Multiplatform 的核心价值：
 *    - 一次编写，所有平台共享
 *    - 避免在每个平台重复定义相同的数据模型
 *
 * 数据类说明：
 * - data class 自动生成 equals()、hashCode()、toString()、copy()
 * - 非常适合作为不可变数据模型
 */
data class TodoItem(
    /**
     * Todo 的唯一标识符
     * 使用 String 类型，所有平台都原生支持
     */
    val id: String,

    /**
     * Todo 的标题内容
     */
    val title: String,

    /**
     * Todo 的完成状态
     * true = 已完成，false = 未完成
     */
    val completed: Boolean = false
)

