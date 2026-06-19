package com.taskmanager.model

/**
 * 任务优先级枚举
 * 四档重要程度：高、中高、中、低
 */
enum class Priority(val level: Int, val displayName: String) {
    HIGH(4, "高优先级"),
    MEDIUM_HIGH(3, "中高优先级"),
    MEDIUM(2, "中优先级"),
    LOW(1, "低优先级");

    companion object {
        fun fromLevel(level: Int): Priority {
            return values().find { it.level == level } ?: MEDIUM
        }
    }
}

/**
 * 任务数据模型
 */
data class Task(
    val id: Long = System.currentTimeMillis(),
    val content: String,
    val date: String, // 格式：yyyy-MM-dd
    val priority: Priority,
    val isCompleted: Boolean = false,
    val createTime: Long = System.currentTimeMillis()
) {
    /**
     * 获取优先级对应的背景资源
     */
    fun getPriorityBackgroundRes(): Int {
        return when (priority) {
            Priority.HIGH -> com.taskmanager.R.drawable.bg_priority_high
            Priority.MEDIUM_HIGH -> com.taskmanager.R.drawable.bg_priority_medium_high
            Priority.MEDIUM -> com.taskmanager.R.drawable.bg_priority_medium
            Priority.LOW -> com.taskmanager.R.drawable.bg_priority_low
        }
    }
}
