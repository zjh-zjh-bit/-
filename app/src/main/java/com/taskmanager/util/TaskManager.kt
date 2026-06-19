package com.taskmanager.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.taskmanager.model.Task

/**
 * 任务管理器
 * 负责任务的CRUD操作和数据持久化
 */
object TaskManager {

    private const val PREF_NAME = "task_manager_prefs"
    private const val KEY_TASKS = "tasks"
    private const val KEY_TASK_COUNTER = "task_counter"

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private var taskCounter: Long = 0

    fun getInstance(context: Context): TaskManager {
        if (!::prefs.isInitialized) {
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            taskCounter = prefs.getLong(KEY_TASK_COUNTER, System.currentTimeMillis())
        }
        return this
    }

    /**
     * 获取所有任务
     */
    fun getAllTasks(): List<Task> {
        val json = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Task>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 按日期获取任务
     */
    fun getTasksByDate(date: String): List<Task> {
        return getAllTasks().filter { it.date == date }
    }

    /**
     * 添加任务
     */
    fun addTask(task: Task): Task {
        val tasks = getAllTasks().toMutableList()
        val newTask = task.copy(id = generateTaskId())
        tasks.add(newTask)
        saveTasks(tasks)
        return newTask
    }

    /**
     * 更新任务状态
     */
    fun updateTaskStatus(taskId: Long, isCompleted: Boolean) {
        val tasks = getAllTasks().toMutableList()
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            tasks[index] = tasks[index].copy(isCompleted = isCompleted)
            saveTasks(tasks)
        }
    }

    /**
     * 删除任务
     */
    fun deleteTask(taskId: Long) {
        val tasks = getAllTasks().toMutableList()
        tasks.removeAll { it.id == taskId }
        saveTasks(tasks)
    }

    /**
     * 更新任务内容
     */
    fun updateTask(taskId: Long, content: String, date: String, priority: com.taskmanager.model.Priority) {
        val tasks = getAllTasks().toMutableList()
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            tasks[index] = tasks[index].copy(content = content, date = date, priority = priority)
            saveTasks(tasks)
        }
    }

    private fun generateTaskId(): Long {
        taskCounter++
        prefs.edit().putLong(KEY_TASK_COUNTER, taskCounter).apply()
        return taskCounter
    }

    private fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString(KEY_TASKS, json).apply()
    }
}