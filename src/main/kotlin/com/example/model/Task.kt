package com.example.model

enum class Priority {
    Low, Medium, High, Vital
}

data class Task(
    val name: String,
    val description: String,
    val priority: Priority
)

fun Task.toHtmlRow(): String =
    """
        <tr>
            <td>$name</td>
            <td>$description</td>
            <td>$priority</td>
        </tr>
    """.trimIndent()

fun List<Task>.toHtmlTable(): String =
    joinToString(
        prefix = "<table rules=\"all\">",
        postfix = "</table>",
        separator = "\n"
    ) { it.toHtmlRow() }
