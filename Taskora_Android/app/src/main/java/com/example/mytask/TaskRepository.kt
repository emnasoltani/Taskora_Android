package com.example.mytask

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Stockage local persistant compatible avec les anciennes tâches MyTask. */
object TaskRepository {
    private const val PREFS = "mytask_storage"
    private const val KEY_TASKS = "tasks"
    private val tasks = mutableListOf<Task>()
    private var loaded = false
    private var nextId = 1L

    @Synchronized fun getTasks(context: Context): MutableList<Task> {
        load(context)
        return tasks
    }

    @Synchronized fun add(context: Context, title: String, description: String, date: String,
                          category: String, priority: String) {
        load(context)
        tasks.add(Task(nextId++, title, description, date, false, category, priority))
        save(context)
    }

    @Synchronized fun update(context: Context, id: Long, title: String, description: String,
                             date: String, category: String, priority: String) {
        load(context)
        tasks.find { it.id == id }?.apply {
            this.title = title; this.description = description; this.date = date
            this.category = category; this.priority = priority
        }
        save(context)
    }

    @Synchronized fun delete(context: Context, id: Long) {
        load(context); tasks.removeAll { it.id == id }; save(context)
    }

    @Synchronized fun setCompleted(context: Context, id: Long, completed: Boolean) {
        load(context); tasks.find { it.id == id }?.completed = completed; save(context)
    }

    private fun load(context: Context) {
        if (loaded) return
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TASKS, "[]") ?: "[]"
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                tasks.add(Task(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    description = item.optString("description"),
                    date = item.optString("date"),
                    completed = item.optBoolean("completed"),
                    category = item.optString("category", "Personnel"),
                    priority = item.optString("priority", "Moyenne")
                ))
            }
            nextId = (tasks.maxOfOrNull { it.id } ?: 0L) + 1L
        } catch (_: Exception) { tasks.clear(); nextId = 1L }
        loaded = true
    }

    private fun save(context: Context) {
        val array = JSONArray()
        tasks.forEach { t -> array.put(JSONObject().apply {
            put("id", t.id); put("title", t.title); put("description", t.description)
            put("date", t.date); put("completed", t.completed)
            put("category", t.category); put("priority", t.priority)
        }) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_TASKS, array.toString()).apply()
    }
}
