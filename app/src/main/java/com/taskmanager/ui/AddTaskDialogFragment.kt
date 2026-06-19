package com.taskmanager.ui

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.taskmanager.R
import com.taskmanager.model.Priority
import com.taskmanager.model.Task
import com.taskmanager.util.DateUtil
import java.util.Calendar

/**
 * 添加任务对话框
 */
class AddTaskDialogFragment : DialogFragment() {

    private var listener: OnTaskAddedListener? = null
    private lateinit var etContent: EditText
    private lateinit var tvDate: TextView
    private lateinit var radioGroupPriority: RadioGroup
    private lateinit var btnCancel: Button
    private lateinit var btnConfirm: Button

    private var selectedDate: String = DateUtil.getTodayDate()
    private var selectedPriority: Priority = Priority.MEDIUM

    interface OnTaskAddedListener {
        fun onTaskAdded(task: Task)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnTaskAddedListener) {
            listener = context
        } else if (parentFragment is OnTaskAddedListener) {
            listener = parentFragment as OnTaskAddedListener
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = inflater.inflate(R.layout.dialog_add_task, container, false)

        initViews(view)
        setupListeners()

        return view
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun initViews(view: View) {
        etContent = view.findViewById(R.id.etContent)
        tvDate = view.findViewById(R.id.tvDate)
        radioGroupPriority = view.findViewById(R.id.radioGroupPriority)
        btnCancel = view.findViewById(R.id.btnCancel)
        btnConfirm = view.findViewById(R.id.btnConfirm)

        // 设置默认日期
        tvDate.text = DateUtil.formatDateForDisplay(selectedDate)

        // 设置默认优先级
        val defaultRadioButton = when (selectedPriority) {
            Priority.HIGH -> view.findViewById<RadioButton>(R.id.rbHigh)
            Priority.MEDIUM_HIGH -> view.findViewById<RadioButton>(R.id.rbMediumHigh)
            Priority.MEDIUM -> view.findViewById<RadioButton>(R.id.rbMedium)
            Priority.LOW -> view.findViewById<RadioButton>(R.id.rbLow)
        }
        defaultRadioButton?.isChecked = true
    }

    private fun setupListeners() {
        // 日期选择
        tvDate.setOnClickListener {
            showDatePicker()
        }

        // 优先级选择
        radioGroupPriority.setOnCheckedChangeListener { _, checkedId ->
            selectedPriority = when (checkedId) {
                R.id.rbHigh -> Priority.HIGH
                R.id.rbMediumHigh -> Priority.MEDIUM_HIGH
                R.id.rbMedium -> Priority.MEDIUM
                R.id.rbLow -> Priority.LOW
                else -> Priority.MEDIUM
            }
        }

        // 取消按钮
        btnCancel.setOnClickListener {
            dismiss()
        }

        // 确定按钮
        btnConfirm.setOnClickListener {
            val content = etContent.text.toString().trim()
            if (content.isNotEmpty()) {
                val task = Task(
                    content = content,
                    date = selectedDate,
                    priority = selectedPriority
                )
                listener?.onTaskAdded(task)
                dismiss()
            } else {
                etContent.error = "请输入任务内容"
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                selectedDate = String.format(
                    "%04d-%02d-%02d",
                    selectedYear,
                    selectedMonth + 1,
                    selectedDay
                )
                tvDate.text = DateUtil.formatDateForDisplay(selectedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    companion object {
        fun newInstance(): AddTaskDialogFragment {
            return AddTaskDialogFragment()
        }
    }
}
