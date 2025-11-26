package com.example.model

object TaskRepository {

    private val tasks = mutableListOf(
        Task("cleaning", "Clean the house", Priority.Low),
        Task("gardening", "Mow the lawn", Priority.Medium),
        Task("shopping", "Buy the groceries", Priority.High),
        Task("painting", "Paint the fence", Priority.Medium)
    )

    fun all(): List<Task> = tasks

    fun byPriority(priority: Priority): List<Task> =
        tasks.filter { it.priority == priority }

    fun findByName(name: String): Task? =
        tasks.find { it.name.equals(name, ignoreCase = true) }

    fun add(task: Task) {
        if (findByName(task.name) != null) {
            throw IllegalStateException("Task with this name already exists")
        }
        tasks.add(task)
    }
}