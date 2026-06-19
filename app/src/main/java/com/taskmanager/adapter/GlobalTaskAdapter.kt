package com.taskmanager.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.taskmanager.R
import com.taskmanager.model.Task
import com.taskmanager.util.DateUtil

/**
 * 全局任务列表适配器
 * 竖向日期分组 + 时间线布局
 */
class GlobalTaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskStatusChange: (Task, Boolean) -> Unit,
    private val onTaskDelete: (Task) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_DATE_HEADER = 0
        private const val VIEW_TYPE_TASK = 1
    }

    private val items: MutableList<Any> = mutableListOf()

    /**
     * 提交按日期分组的任务数据
     */
    fun submitTasks(groupedTasks: Map<String, List<Task>>) {
        items.clear()
        for ((date, tasks) in groupedTasks) {
            items.add(date) // 日期标题
            items.addAll(tasks) // 该日期下的任务
        }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is String -> VIEW_TYPE_DATE_HEADER
            is Task -> VIEW_TYPE_TASK
            else -> throw IllegalArgumentException("Unknown item type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_DATE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_date_header, parent, false)
                DateHeaderViewHolder(view)
            }
            VIEW_TYPE_TASK -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_task_timeline, parent, false)
                TaskViewHolder(view)
            }
            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is DateHeaderViewHolder -> {
                val date = items[position] as String
                holder.bind(date)
            }
            is TaskViewHolder -> {
                val task = items[position] as Task
                holder.bind(task)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    /**
     * 日期标题 ViewHolder
     */
    inner class DateHeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvCountdown: TextView = itemView.findViewById(R.id.tvCountdown)
        private val tvTaskCount: TextView = itemView.findViewById(R.id.tvTaskCount)

        fun bind(date: String) {
            tvDate.text = DateUtil.formatDateWithWeek(date)

            // 设置日期倒计时（非今天显示）
            val countdown = DateUtil.getCountdownText(date)
            if (countdown != "今天") {
                tvCountdown.text = countdown
                tvCountdown.visibility = View.VISIBLE
            } else {
                tvCountdown.visibility = View.GONE
            }

            // 计算该日期下的任务数量
            val taskCount = getTaskCountForDate(date)
            val completedCount = getCompletedTaskCountForDate(date)
            tvTaskCount.text = "$completedCount/$taskCount 已完成"
        }

        private fun getTaskCountForDate(date: String): Int {
            var count = 0
            var foundDate = false
            for (item in items) {
                if (item is String) {
                    if (item == date) {
                        foundDate = true
                    } else if (foundDate) {
                        break
                    }
                } else if (foundDate && item is Task) {
                    count++
                }
            }
            return count
        }

        private fun getCompletedTaskCountForDate(date: String): Int {
            var count = 0
            var foundDate = false
            for (item in items) {
                if (item is String) {
                    if (item == date) {
                        foundDate = true
                    } else if (foundDate) {
                        break
                    }
                } else if (foundDate && item is Task && item.isCompleted) {
                    count++
                }
            }
            return count
        }
    }

    /**
     * 任务项 ViewHolder（时间线样式）
     */
    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
        private val timelineDot: View = itemView.findViewById(R.id.timelineDot)

        fun bind(task: Task) {
            // 设置任务内容
            tvContent.text = task.content

            // 设置优先级标签
            tvPriority.text = task.priority.displayName
            tvPriority.setBackgroundResource(task.getPriorityBackgroundRes())

            // 设置完成状态
            checkBox.isChecked = task.isCompleted
            updateTaskStyle(task.isCompleted)

            // 点击整个任务项切换状态
            itemView.setOnClickListener {
                onTaskClick(task)
            }

            // 长按删除任务
            itemView.setOnLongClickListener {
                onTaskDelete(task)
                true
            }

            // 复选框状态变化
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (checkBox.isPressed) {
                    onTaskStatusChange(task, isChecked)
                    updateTaskStyle(isChecked)
                }
            }
        }

        /**
         * 更新任务样式（完成状态下添加划线）
         */
        private fun updateTaskStyle(isCompleted: Boolean) {
            if (isCompleted) {
                tvContent.paintFlags = tvContent.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvContent.alpha = 0.5f
                tvPriority.alpha = 0.5f
                timelineDot.alpha = 0.5f
            } else {
                tvContent.paintFlags = tvContent.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvContent.alpha = 1.0f
                tvPriority.alpha = 1.0f
                timelineDot.alpha = 1.0f
            }
        }
    }
}
