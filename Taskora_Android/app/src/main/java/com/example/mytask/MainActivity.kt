package com.example.mytask

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var adapter: TaskAdapter
    private lateinit var allTasks: MutableList<Task>
    private var selectedFilter = "Toutes"
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        allTasks = TaskRepository.getTasks(this)
        adapter = TaskAdapter(mutableListOf(),
            onEdit = { task -> startActivity(Intent(this, AddTaskActivity::class.java)
                .putExtra(AddTaskActivity.EXTRA_TASK_ID, task.id)) },
            onDelete = { task -> confirmDelete(task) },
            onCheck = { task, checked -> TaskRepository.setCompleted(this, task.id, checked); refreshTasks() }
        )
        findViewById<RecyclerView>(R.id.recyclerTasks).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            isNestedScrollingEnabled = false
        }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
        findViewById<EditText>(R.id.edtSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim().orEmpty(); refreshTasks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        setupFilter(R.id.filterAll, "Toutes")
        setupFilter(R.id.filterActive, "En cours")
        setupFilter(R.id.filterDone, "Terminées")
        refreshTasks()
    }

    private fun setupFilter(id: Int, value: String) {
        findViewById<Button>(id).setOnClickListener { selectedFilter = value; refreshTasks() }
    }

    override fun onResume() { super.onResume(); if (::adapter.isInitialized) refreshTasks() }

    private fun confirmDelete(task: Task) {
        AlertDialog.Builder(this).setTitle("Supprimer cette tâche ?")
            .setMessage("« ${task.title} » sera supprimée définitivement.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ -> TaskRepository.delete(this, task.id); refreshTasks() }
            .show()
    }

    private fun refreshTasks() {
        allTasks = TaskRepository.getTasks(this)
        val completed = allTasks.count { it.completed }
        val total = allTasks.size
        findViewById<TextView>(R.id.txtTotal).text = total.toString()
        findViewById<TextView>(R.id.txtDone).text = completed.toString()
        findViewById<TextView>(R.id.txtRemaining).text = (total - completed).toString()
        findViewById<ProgressBar>(R.id.progressTasks).progress =
            if (total == 0) 0 else (completed * 100 / total)
        val visible = allTasks.filter { task ->
            val filterOk = when (selectedFilter) {
                "En cours" -> !task.completed
                "Terminées" -> task.completed
                else -> true
            }
            filterOk && (task.title.contains(query, true) ||
                task.description.contains(query, true) || task.category.contains(query, true))
        }.sortedWith(compareBy<Task> { it.completed }.thenBy { it.date })
        adapter.replaceTasks(visible)
        findViewById<TextView>(R.id.txtEmpty).visibility = if (visible.isEmpty()) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.txtEmpty).text =
            if (total == 0) "Aucune tâche pour le moment.\nAjoute ta première tâche !" else "Aucun résultat.\nEssaie un autre filtre ou une autre recherche."
    }
}
