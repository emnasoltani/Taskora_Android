package com.example.mytask

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onCheck: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val description: TextView = view.findViewById(R.id.txtDescription)
        val date: TextView = view.findViewById(R.id.txtDate)
        val meta: TextView = view.findViewById(R.id.txtMeta)
        val priority: TextView = view.findViewById(R.id.txtPriority)
        val checkBox: CheckBox = view.findViewById(R.id.checkTask)
        val edit: Button = view.findViewById(R.id.btnEdit)
        val delete: Button = view.findViewById(R.id.btnDelete)
    }

    fun replaceTasks(newTasks: List<Task>) {
        tasks.clear(); tasks.addAll(newTasks); notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder =
        TaskViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false))

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.title.text = task.title
        holder.description.text = task.description
        holder.description.visibility = if (task.description.isBlank()) View.GONE else View.VISIBLE
        holder.date.text = "Échéance  ·  ${task.date}"
        holder.meta.text = task.category
        holder.priority.text = "Priorité ${task.priority.lowercase()}"
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.completed
        holder.title.paintFlags = if (task.completed)
            holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        else holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        holder.checkBox.setOnCheckedChangeListener { _, checked -> onCheck(task, checked) }
        holder.edit.setOnClickListener { onEdit(task) }
        holder.delete.setOnClickListener { onDelete(task) }
    }
    override fun getItemCount(): Int = tasks.size
}
