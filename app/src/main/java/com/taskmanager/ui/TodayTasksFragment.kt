package com.taskmanager.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.taskmanager.R
import com.taskmanager.adapter.TodayTaskAdapter
import com.taskmanager.model.Task
import com.taskmanager.util.DateUtil
import com.taskmanager.util.TaskManager
import com.taskmanager.util.TaskSorter

/**
 * 当天任务池 Fragment
 * 竖向列表布局
 */
class TodayTasksFragment : Fragment(), AddTaskDialogFragment.OnTaskAddedListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvDateTitle: TextView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: TodayTaskAdapter
    private lateinit var taskManager: TaskManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_today_tasks, container, false)

        taskManager = TaskManager.getInstance(requireContext())

        initViews(view)
        setupRecyclerView()
        loadTasks()

        return view
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerView)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        tvDateTitle = view.findViewById(R.id.tvDateTitle)
        fabAdd = view.findViewById(R.id.fabAdd)

        // 设置日期标题
        tvDateTitle.text = DateUtil.formatDateWithWeek(DateUtil.getTodayDate())

        // 添加任务按钮
        fabAdd.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = TodayTaskAdapter(
            onTaskClick = { task ->
                // 点击任务切换完成状态
                toggleTaskStatus(task)
            },
            onTaskStatusChange = { task, isCompleted ->
                updateTaskStatus(task, isCompleted)
            },
            onTaskDelete = { task ->
                // 长按删除任务
                showDeleteConfirmDialog(task)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun showDeleteConfirmDialog(task: Task) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除任务")
            .setMessage("确定要删除任务「${task.content}」吗？")
            .setPositiveButton("删除") { _, _ ->
                deleteTask(task)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun deleteTask(task: Task) {
        taskManager.deleteTask(task.id)
        loadTasks()
    }

    private fun loadTasks() {
        val today = DateUtil.getTodayDate()
        val tasks = taskManager.getTasksByDate(today)
        val sortedTasks = TaskSorter.sortTasks(tasks)

        if (sortedTasks.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            adapter.submitTasks(sortedTasks)
        }
    }

    private fun toggleTaskStatus(task: Task) {
        val newStatus = !task.isCompleted
        updateTaskStatus(task, newStatus)
    }

    private fun updateTaskStatus(task: Task, isCompleted: Boolean) {
        taskManager.updateTaskStatus(task.id, isCompleted)
        loadTasks()
    }

    private fun showAddTaskDialog() {
        val dialog = AddTaskDialogFragment.newInstance()
        dialog.show(childFragmentManager, "AddTaskDialog")
    }

    override fun onTaskAdded(task: Task) {
        taskManager.addTask(task)
        loadTasks()
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    /**
     * 刷新任务列表（供外部调用）
     */
    fun refreshTasks() {
        if (isAdded) {
            loadTasks()
        }
    }
}
