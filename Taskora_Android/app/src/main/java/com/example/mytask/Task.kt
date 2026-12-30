package com.example.mytask

data class Task(
    val id: Long,
    var title: String,
    var description: String,
    var date: String,
    var completed: Boolean = false,
    var category: String = "Personnel",
    var priority: String = "Moyenne"
)
