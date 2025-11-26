package com.example

import com.example.model.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.http.content.*
import io.ktor.server.routing.*

fun Application.configureRouting() {

    routing {

        // Старый Hello World можно оставить
        get("/") {
            call.respondText("Hello World!")
        }

        // Статика для HTML-формы (будет в resources/task-ui)
        staticResources("/task-ui", "task-ui")

        // GET /tasks — таблица всех задач
        get("/tasks") {
            val tasks = TaskRepository.all()
            call.respondText(
                text = tasks.toHtmlTable(),
                contentType = ContentType.Text.Html
            )
        }

        // GET /tasks/byPriority/{priority}
        get("/tasks/byPriority/{priority?}") {
            val priorityText = call.parameters["priority"]
            if (priorityText == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            val priority = try {
                Priority.valueOf(priorityText)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            val tasks = TaskRepository.byPriority(priority)
            if (tasks.isEmpty()) {
                call.respond(HttpStatusCode.NotFound)
                return@get
            }

            call.respondText(
                text = tasks.toHtmlTable(),
                contentType = ContentType.Text.Html
            )
        }

        // POST /tasks — добавление новой задачи из формы
        post("/tasks") {
            val params = call.receiveParameters()
            val name = params["name"] ?: ""
            val description = params["description"] ?: ""
            val priorityText = params["priority"] ?: ""

            if (name.isBlank() || description.isBlank() || priorityText.isBlank()) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            val priority = try {
                Priority.valueOf(priorityText)
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            try {
                TaskRepository.add(Task(name, description, priority))
                call.respond(HttpStatusCode.NoContent)
            } catch (e: IllegalStateException) {
                call.respond(HttpStatusCode.BadRequest) // дубликат имени
            }
        }
    }
}
