package com.example.mytask

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {
    companion object { const val EXTRA_TASK_ID = "task_id" }
    private var taskId = -1L
    private lateinit var dateField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)
        val title = findViewById<EditText>(R.id.edtTitle)
        val description = findViewById<EditText>(R.id.edtDescription)
        dateField = findViewById(R.id.edtDate)
        val category = findViewById<Spinner>(R.id.spinnerCategory)
        val priority = findViewById<Spinner>(R.id.spinnerPriority)
        val save = findViewById<Button>(R.id.btnSave)
        category.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Études", "Travail", "Personnel", "Santé", "Autre"))
        priority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("Basse", "Moyenne", "Haute"))
        dateField.setOnClickListener { showDatePicker() }

        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId != -1L) {
            val task = TaskRepository.getTasks(this).find { it.id == taskId }
            if (task == null) { finish(); return }
            findViewById<TextView>(R.id.txtFormTitle).text = "Modifier la tâche"
            title.setText(task.title); description.setText(task.description); dateField.setText(task.date)
            category.setSelection((category.adapter as ArrayAdapter<String>).getPosition(task.category).coerceAtLeast(0))
            priority.setSelection((priority.adapter as ArrayAdapter<String>).getPosition(task.priority).coerceAtLeast(0))
            save.text = "Enregistrer les modifications"
        }

        save.setOnClickListener {
            val t = title.text.toString().trim()
            val d = description.text.toString().trim()
            val dt = dateField.text.toString().trim()
            if (t.isEmpty() || dt.isEmpty()) {
                Toast.makeText(this, "Le titre et la date sont obligatoires.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (taskId == -1L) TaskRepository.add(this, t, d, dt, category.selectedItem.toString(), priority.selectedItem.toString())
            else TaskRepository.update(this, taskId, t, d, dt, category.selectedItem.toString(), priority.selectedItem.toString())
            Toast.makeText(this, if (taskId == -1L) "Tâche ajoutée !" else "Tâche modifiée !", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            cal.set(year, month, day)
            dateField.setText(SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(cal.time))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
}
