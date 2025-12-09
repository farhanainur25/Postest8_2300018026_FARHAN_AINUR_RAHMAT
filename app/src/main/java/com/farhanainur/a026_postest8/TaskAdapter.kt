package com.farhanainur.a026_postest8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.farhanainur.a026_postest8.databinding.ItemTaskBinding

class TaskAdapter(
    private val onEditClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit,
    private val onCheckClick: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val taskList = ArrayList<Task>()

    fun setData(list: List<Task>) {
        taskList.clear()
        taskList.addAll(list)
        notifyDataSetChanged()
    }

    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        with(holder.binding) {
            tvTitle.text = task.title
            tvDesc.text = task.description
            tvDate.text = task.date

            // Set state checkbox tanpa memicu listener
            cbTask.setOnCheckedChangeListener(null)
            cbTask.isChecked = task.isCompleted

            toggleStrikeThrough(tvTitle, task.isCompleted)

            // Listener klik area kartu untuk Edit
            root.setOnClickListener { onEditClick(task) }

            // Listener klik sampah untuk Hapus
            btnDelete.setOnClickListener { onDeleteClick(task) }

            // Listener Checkbox
            cbTask.setOnCheckedChangeListener { _, isChecked ->
                toggleStrikeThrough(tvTitle, isChecked)
                onCheckClick(task, isChecked)
            }
        }
    }

    private fun toggleStrikeThrough(textView: android.widget.TextView, isChecked: Boolean) {
        if (isChecked) {
            textView.paintFlags = textView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            textView.alpha = 0.5f // Efek pudar
        } else {
            textView.paintFlags = textView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            textView.alpha = 1.0f
        }
    }

    override fun getItemCount() = taskList.size
}