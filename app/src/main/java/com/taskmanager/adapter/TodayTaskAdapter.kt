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

/**
 * 当天任务列表适配器
 * 竖向列表布局
 */
class TodayTaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskStatusChange: (Task, Boolean) -> Unit,
    private val onTaskDelete: (Task) -> Unit
) : RecyclerView.Adapter<TodayTaskAdapter.TaskViewHolder>() {

    private var tasks: List<Task> = emptyList()

    fun submitTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)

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
            } else {
                tvContent.paintFlags = tvContent.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvContent.alpha = 1.0f
                tvPriority.alpha = 1.0f
            }
        }
    }
}
