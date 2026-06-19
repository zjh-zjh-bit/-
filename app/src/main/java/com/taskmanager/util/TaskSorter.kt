package com.taskmanager.util

import com.taskmanager.model.Task

/**
 * 任务排序工具类
 */
object TaskSorter {

    /**
     * 按日期分组并排序
     * @param tasks 任务列表
     * @return 按日期分组的任务Map，日期为key，任务列表为value
     */
    fun sortAndGroupByDate(tasks: List<Task>): Map<String, List<Task>> {
        return tasks
            .sortedWith(compareBy({ it.date }, { -it.priority.level }, { it.createTime }))
            .groupBy { it.date }
            .toSortedMap()
    }

    /**
     * 排序任务列表
     * 按优先级降序，创建时间升序
     * @param tasks 任务列表
     * @return 排序后的任务列表
     */
    fun sortTasks(tasks: List<Task>): List<Task> {
        return tasks.sortedWith(
            compareBy<Task> { -it.priority.level }
                .thenBy { it.createTime }
        )
    }
}